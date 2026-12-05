package ru.itmo.sharely.core.service.auth;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {

    public static final int MAX_FAILURES = 5;
    public static final Duration LOCK_TIME = Duration.ofMinutes(5);

    private final Map<String, Attempts> attempts = new ConcurrentHashMap<>();

    public boolean isLocked(String email) {
        Attempts a = attempts.get(email);
        return a != null && a.lockedUntil != null && a.lockedUntil.isAfter(Instant.now());
    }

    public void failed(String email) {
        attempts.compute(email, (key, a) -> {
            Attempts next = (a == null || a.lockedUntil != null) ? new Attempts(0, null) : a;
            int failures = next.failures + 1;
            Instant lockedUntil = failures >= MAX_FAILURES ? Instant.now().plus(LOCK_TIME) : null;
            return new Attempts(failures, lockedUntil);
        });
    }

    public void succeeded(String email) {
        attempts.remove(email);
    }

    private record Attempts(int failures, Instant lockedUntil) {
    }
}
