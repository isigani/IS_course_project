package ru.itmo.sharely.core.service.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

class OneTimeSecretStore<K> {

    private final Duration ttl;
    private final int maxAttempts;
    private final Map<K, Entry> entries = new ConcurrentHashMap<>();

    OneTimeSecretStore(Duration ttl, int maxAttempts) {
        this.ttl = ttl;
        this.maxAttempts = maxAttempts;
    }

    void put(K key, String secret) {
        entries.put(key, new Entry(hash(secret), Instant.now(), Instant.now().plus(ttl), 0));
    }

    Optional<Instant> issuedAt(K key) {
        return Optional.ofNullable(entries.get(key)).filter(e -> e.expiresAt.isAfter(Instant.now())).map(Entry::issuedAt);
    }

    boolean check(K key, String secret) {
        Entry entry = entries.get(key);
        if (entry == null || entry.expiresAt.isBefore(Instant.now()) || entry.attempts >= maxAttempts) {
            entries.remove(key);
            return false;
        }
        if (MessageDigest.isEqual(entry.hash.getBytes(StandardCharsets.UTF_8),
                hash(secret).getBytes(StandardCharsets.UTF_8))) {
            entries.remove(key);
            return true;
        }
        entries.computeIfPresent(key, (k, e) -> new Entry(e.hash, e.issuedAt, e.expiresAt, e.attempts + 1));
        return false;
    }

    static String hash(String secret) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(secret.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private record Entry(String hash, Instant issuedAt, Instant expiresAt, int attempts) {
    }
}
