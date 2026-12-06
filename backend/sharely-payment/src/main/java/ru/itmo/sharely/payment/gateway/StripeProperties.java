package ru.itmo.sharely.payment.gateway;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "sharely.stripe")
public record StripeProperties(
        String secretKey,
        String publishableKey,
        String webhookSecret,
        @DefaultValue("rub") String currency
) {

    public StripeProperties {
        requireTestKey(secretKey, "sk_test_", "rk_test_");
        requireTestKey(publishableKey, "pk_test_");
    }

    public boolean enabled() {
        return isSet(secretKey);
    }

    public boolean webhookEnabled() {
        return isSet(webhookSecret);
    }

    private static void requireTestKey(String key, String... prefixes) {
        if (!isSet(key)) {
            return;
        }
        for (String prefix : prefixes) {
            if (key.startsWith(prefix)) {
                return;
            }
        }
        throw new IllegalStateException("Разрешены только тестовые ключи Stripe с префиксом " + String.join(" или ", prefixes));
    }

    private static boolean isSet(String value) {
        return value != null && !value.isBlank();
    }
}
