package ru.itmo.sharely.payment.gateway;

import com.stripe.StripeClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@EnableConfigurationProperties(StripeProperties.class)
public class GatewayConfig {

    @Bean
    public PaymentGateway paymentGateway(StripeProperties properties) {
        PaymentGateway gateway = properties.enabled()
                ? new StripePaymentGateway(new StripeClient(properties.secretKey()), properties)
                : new EmulatedPaymentGateway();
        log.atInfo()
                .addKeyValue("mode", gateway.mode())
                .addKeyValue("currency", properties.currency())
                .addKeyValue("webhook", properties.webhookEnabled())
                .log(properties.enabled() ? "Платежи идут через Stripe в тестовом режиме"
                        : "Ключ Stripe не задан, платежи эмулируются");
        return gateway;
    }
}
