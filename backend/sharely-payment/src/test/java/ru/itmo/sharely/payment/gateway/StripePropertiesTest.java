package ru.itmo.sharely.payment.gateway;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StripePropertiesTest {

    @Test
    void liveKeysAreRefused() {
        assertThatThrownBy(() -> new StripeProperties("sk_live_abc", null, null, "rub"))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> new StripeProperties("sk_test_abc", "pk_live_abc", null, "rub"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void testKeysEnableStripe() {
        StripeProperties properties = new StripeProperties("sk_test_abc", "pk_test_abc", "whsec_abc", "rub");
        assertThat(properties.enabled()).isTrue();
        assertThat(properties.webhookEnabled()).isTrue();
        assertThat(new StripeProperties("", null, null, "rub").enabled()).isFalse();
    }
}
