package ru.itmo.sharely.payment.service.checkout;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import ru.itmo.sharely.payment.entity.Payment;
import ru.itmo.sharely.payment.gateway.PaymentGateway;
import ru.itmo.sharely.payment.repository.PaymentRepository;

import java.time.OffsetDateTime;

@Slf4j
@Configuration
@EnableScheduling
@RequiredArgsConstructor
public class PaymentReconciler {

    private static final String EMULATOR = "emulator";

    private final PaymentRepository payments;
    private final PaymentGateway gateway;
    private final CheckoutService checkout;

    @Scheduled(fixedDelayString = "${sharely.payments.reconcile-interval:1m}",
            initialDelayString = "${sharely.payments.reconcile-initial-delay:30s}")
    public void reconcile() {
        if (EMULATOR.equals(gateway.mode())) {
            return;
        }

        var pending = payments.findByStatusAndTypeNotAndStripePaymentIdIsNotNullAndCreatedAtBefore(
                Payment.Status.PENDING, Payment.Type.REFUND, OffsetDateTime.now().minusMinutes(1));
        for (Payment payment : pending) {
            try {
                checkout.reconcile(payment.getId());
            } catch (RuntimeException e) {
                log.atWarn()
                        .addKeyValue("paymentId", payment.getId())
                        .addKeyValue("error", e.getMessage())
                        .log("Не удалось сверить платеж со Stripe, повторим позже");
            }
        }
    }
}
