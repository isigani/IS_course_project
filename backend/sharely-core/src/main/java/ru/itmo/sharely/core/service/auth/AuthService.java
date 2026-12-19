package ru.itmo.sharely.core.service.auth;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.common.EntityRepository;
import ru.itmo.sharely.common.security.CurrentUser;
import ru.itmo.sharely.core.dto.user.AppUserDto;
import ru.itmo.sharely.core.dto.auth.AuthDto;
import ru.itmo.sharely.core.entity.user.AppUser;
import ru.itmo.sharely.core.entity.user.ClientProfile;
import ru.itmo.sharely.core.repository.user.AppUserRepository;
import ru.itmo.sharely.core.service.system.OutboxPublisher;

import java.time.OffsetDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String BAD_CREDENTIALS = "Неверная почта или пароль";

    private final AppUserRepository users;
    private final EntityRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final LoginAttemptService loginAttempts;
    private final EmailVerificationService emailVerification;
    private final OutboxPublisher outbox;

    private volatile String dummyHash;

    @Transactional
    public AuthDto.TokenResponse register(AuthDto.RegisterRequest request) {
        String email = Emails.normalize(request.email());
        if (users.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("Пользователь с такой почтой уже зарегистрирован");
        }
        if (users.existsByPhone(request.phone())) {
            throw ApiException.conflict("Пользователь с таким телефоном уже зарегистрирован");
        }

        AppUser user = new AppUser();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPhone(request.phone());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(AppUser.Role.CLIENT);
        user = repository.save(user);

        ClientProfile profile = new ClientProfile();
        profile.setUser(user);
        profile.setBirthDate(request.birthDate());
        profile.setPdConsentAt(OffsetDateTime.now());
        repository.save(profile);
        outbox.clientSync(profile);

        emailVerification.sendCode(user);
        log.atInfo().addKeyValue("userId", user.getId()).log("Клиент зарегистрирован");
        return tokenService.issue(user);
    }

    @Transactional(readOnly = true)
    public AuthDto.TokenResponse login(AuthDto.LoginRequest request) {
        String email = Emails.normalize(request.email());
        if (loginAttempts.isLocked(email)) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS,
                    "Слишком много неудачных попыток входа, попробуйте через несколько минут");
        }

        AppUser user = users.findByEmailIgnoreCase(email).orElse(null);
        String hash = user != null ? user.getPasswordHash() : dummyHash();
        if (!passwordEncoder.matches(request.password(), hash) || user == null) {
            loginAttempts.failed(email);
            log.atWarn().addKeyValue("reason", "BAD_CREDENTIALS").log("Неудачная попытка входа");
            throw new ApiException(HttpStatus.UNAUTHORIZED, BAD_CREDENTIALS);
        }
        loginAttempts.succeeded(email);

        if (user.getBlocked()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Учетная запись заблокирована");
        }
        log.atInfo().addKeyValue("userId", user.getId()).log("Вход выполнен");
        return tokenService.issue(user);
    }

    @Transactional(readOnly = true)
    public AppUserDto.Response me() {
        return AppUserDto.Response.from(users.getRequired(CurrentUser.id()));
    }

    private String dummyHash() {
        if (dummyHash == null) {
            dummyHash = passwordEncoder.encode(UUID.randomUUID().toString());
        }
        return dummyHash;
    }
}
