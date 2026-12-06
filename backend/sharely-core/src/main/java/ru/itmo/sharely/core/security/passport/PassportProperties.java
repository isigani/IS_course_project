package ru.itmo.sharely.core.security.passport;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Base64;

@ConfigurationProperties("sharely.passport")
public record PassportProperties(String key) {

    private static final int KEY_BYTES = 32;

    public PassportProperties {
        if (key == null || key.isBlank()) {
            throw new IllegalStateException("Не задан ключ шифрования паспортов PASSPORT_KEY (32 байта в Base64)");
        }
    }

    public byte[] keyBytes() {
        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(key.strip());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Ключ PASSPORT_KEY должен быть записан в Base64", e);
        }
        if (bytes.length != KEY_BYTES) {
            throw new IllegalStateException("Ключ PASSPORT_KEY должен занимать " + KEY_BYTES + " байта для AES-256");
        }
        return bytes;
    }
}
