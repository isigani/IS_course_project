package ru.itmo.sharely.core.security.passport;

import org.junit.jupiter.api.Test;
import ru.itmo.sharely.common.test.EmbeddedDatabase;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PassportCipherTest {

    private final PassportCipher cipher = new PassportCipher(new PassportProperties(EmbeddedDatabase.PASSPORT_KEY));
    private final PassportData passport = new PassportData("4519", "731846", LocalDate.of(2020, 3, 1));

    @Test
    void encryptsWithRandomIvAndDecryptsBack() {
        byte[] first = cipher.encrypt(passport);
        byte[] second = cipher.encrypt(passport);

        assertThat(first).isNotEqualTo(second);
        assertThat(new String(first, StandardCharsets.ISO_8859_1)).doesNotContain("731846");
        assertThat(cipher.decrypt(first)).contains(passport);
        assertThat(cipher.hash(passport)).hasSize(64).isEqualTo(cipher.hash(passport));
    }

    @Test
    void rejectsTamperedOrForeignData() {
        byte[] encrypted = cipher.encrypt(passport);
        encrypted[encrypted.length - 1] ^= 1;

        assertThat(cipher.decrypt(encrypted)).isEmpty();
        assertThat(cipher.decrypt(new byte[]{1, 2, 3})).isEmpty();
        PassportCipher other = new PassportCipher(new PassportProperties("b3RoZXIta2V5LW90aGVyLWtleS1vdGhlci1rZXktMzI="));
        assertThat(other.decrypt(cipher.encrypt(passport))).isEmpty();
        assertThat(other.hash(passport)).isNotEqualTo(cipher.hash(passport));
    }

    @Test
    void masksAndRequiresAes256Key() {
        assertThat(passport.masked()).isEqualTo("45** ***846");
        assertThat(passport.toString()).doesNotContain("731846");
        assertThatThrownBy(() -> new PassportProperties(" ")).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> new PassportProperties("c2hvcnQ=").keyBytes())
                .hasMessageContaining("32 байта");
    }
}
