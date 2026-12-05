package ru.itmo.sharely.core.service.auth;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.core.entity.AppUser;
import ru.itmo.sharely.core.repository.AppUserRepository;
import ru.itmo.sharely.core.service.system.OutboxPublisher;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailVerificationService {

    public static final Duration CODE_TTL = Duration.ofMinutes(15);
    public static final Duration RESEND_DELAY = Duration.ofSeconds(45);
    public static final int MAX_ATTEMPTS = 5;

    private final SecureRandom random = new SecureRandom();
    private final OneTimeSecretStore<Long> codes = new OneTimeSecretStore<>(CODE_TTL, MAX_ATTEMPTS);

    private final AppUserRepository users;
    private final OutboxPublisher outbox;

    @Transactional
    public void sendCode(AppUser user) {
        if (user.getEmailVerified()) {
            throw ApiException.conflict("Почта уже подтверждена");
        }
        codes.issuedAt(user.getId()).ifPresent(issuedAt -> {
            long wait = Duration.between(Instant.now(), issuedAt.plus(RESEND_DELAY)).toSeconds();
            if (wait > 0) {
                throw new ApiException(HttpStatus.TOO_MANY_REQUESTS,
                        "Отправить код повторно можно через " + wait + " с");
            }
        });
        String code = String.format("%06d", random.nextInt(1_000_000));
        codes.put(user.getId(), code);
        outbox.email(user.getId(), "EMAIL_CONFIRMATION", "Код подтверждения Sharely",
                "Ваш код подтверждения почты: " + code + ". Код действует "
                        + CODE_TTL.toMinutes() + " минут.");
        log.atInfo().addKeyValue("userId", user.getId()).log("Отправлен код подтверждения почты");
    }

    @Transactional
    public void resend(long userId) {
        sendCode(users.getRequired(userId));
    }

    @Transactional
    public void confirm(long userId, String code) {
        AppUser user = users.getRequired(userId);
        if (user.getEmailVerified()) {
            return;
        }
        if (!codes.check(userId, code)) {
            throw ApiException.badRequest("Неверный или устаревший код");
        }
        user.setEmailVerified(true);
        log.atInfo().addKeyValue("userId", userId).log("Почта подтверждена");
    }
}
