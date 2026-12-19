package ru.itmo.sharely.payment.gateway;

import com.stripe.StripeClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.itmo.sharely.payment.repository.PaymentRepository;

import java.util.Optional;

@Slf4j
@Configuration
@EnableConfigurationProperties(StripeProperties.class)
public class GatewayConfig {

    @Bean
    public PaymentGateway paymentGateway(StripeProperties properties, ObjectProvider<PaymentRepository> payments) {
        PaymentGateway gateway = properties.enabled()
                ? new StripePaymentGateway(new StripeClient(properties.secretKey()), properties)
                : new EmulatedPaymentGateway(id -> restore(payments.getObject(), id));
        log.atInfo()
                .addKeyValue("mode", gateway.mode())
                .addKeyValue("currency", properties.currency())
                .addKeyValue("webhook", properties.webhookEnabled())
                .log(properties.enabled() ? "Платежи идут через Stripe в тестовом режиме"
                        : "Ключ Stripe не задан, платежи эмулируются");
        return gateway;
    }

    private static Optional<GatewayPayment> restore(PaymentRepository payments, String id) {
        return payments.findByStripePaymentId(id)
                .map(p -> new GatewayPayment(id, id + "_secret_emul", p.getStatus(), p.getCardLast4()));
    }
}
