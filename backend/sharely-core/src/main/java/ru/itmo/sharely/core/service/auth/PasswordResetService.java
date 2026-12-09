package ru.itmo.sharely.core.service.auth;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.core.entity.user.AppUser;
import ru.itmo.sharely.core.repository.user.AppUserRepository;
import ru.itmo.sharely.core.service.system.OutboxPublisher;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;

@Slf4j
@Service
@RequiredArgsConstructor
public class PasswordResetService {

    public static final Duration TOKEN_TTL = Duration.ofMinutes(30);

    private final SecureRandom random = new SecureRandom();
    private final OneTimeSecretStore<Long> tokens = new OneTimeSecretStore<>(TOKEN_TTL, 3);

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final OutboxPublisher outbox;
    private final LoginAttemptService loginAttempts;

    @Value("${sharely.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    @Transactional
    public void requestReset(String email) {
        users.findByEmailIgnoreCase(Emails.normalize(email))
                .filter(user -> !user.getBlocked())
                .ifPresent(this::sendLink);
    }

    @Transactional
    public void reset(long userId, String token, String newPassword) {
        if (!tokens.check(userId, token)) {
            throw ApiException.badRequest("Ссылка для восстановления пароля недействительна или устарела");
        }
        AppUser user = users.getRequired(userId);
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        loginAttempts.succeeded(user.getEmail());
        log.atInfo().addKeyValue("userId", userId).log("Пароль изменен по ссылке восстановления");
    }

    private void sendLink(AppUser user) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        tokens.put(user.getId(), token);
        String link = frontendUrl + "/password-reset?user=" + user.getId() + "&token=" + token;
        outbox.email(user.getId(), "PASSWORD_RESET", "Восстановление пароля Sharely",
                "Чтобы задать новый пароль, перейдите по ссылке: " + link
                        + ". Ссылка действует " + TOKEN_TTL.toMinutes() + " минут.");
        log.atInfo().addKeyValue("userId", user.getId()).log("Отправлена ссылка восстановления пароля");
    }
}
