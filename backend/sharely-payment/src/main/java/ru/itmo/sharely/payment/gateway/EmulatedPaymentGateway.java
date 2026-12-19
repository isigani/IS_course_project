package ru.itmo.sharely.payment.gateway;

import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.payment.entity.Payment;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public class EmulatedPaymentGateway implements PaymentGateway {

    private static final String MODE = "emulator";
    private static final String DECLINED_CARD = "pm_card_chargeDeclined";
    private static final String DECLINED_LAST4 = "0002";
    private static final Map<String, String> TEST_CARDS = Map.of(
            "pm_card_visa", "4242",
            "pm_card_mastercard", "4444",
            "pm_card_amex", "8431");

    private final Map<String, String> idsByKey = new ConcurrentHashMap<>();
    private final Map<String, GatewayPayment> payments = new ConcurrentHashMap<>();

    private final Function<String, Optional<GatewayPayment>> restore;

    public EmulatedPaymentGateway() {
        this(id -> Optional.empty());
    }

    public EmulatedPaymentGateway(Function<String, Optional<GatewayPayment>> restore) {
        this.restore = restore;
    }

    @Override
    public String mode() {
        return MODE;
    }

    @Override
    public GatewayPayment create(Payment payment) {
        String id = idsByKey.computeIfAbsent(payment.getIdempotencyKey(), key -> {
            String newId = newId("pi_emul_");
            payments.put(newId, new GatewayPayment(newId, newId + "_secret_emul", Payment.Status.PENDING, null));
            return newId;
        });
        return payments.get(id);
    }

    @Override
    public GatewayPayment retrieve(String paymentId) {
        GatewayPayment payment = payments.get(paymentId);
        if (payment == null && paymentId != null && paymentId.startsWith("pi_emul_")) {
            payment = restore.apply(paymentId)
                    .map(saved -> payments.computeIfAbsent(paymentId, id -> saved))
                    .orElse(null);
        }
        if (payment == null) {
            throw new PaymentGatewayException("Платеж не найден в эмуляторе: " + paymentId);
        }
        return payment;
    }

    @Override
    public GatewayPayment confirmWithTestCard(String paymentId, String testPaymentMethod) {
        GatewayPayment current = retrieve(paymentId);
        GatewayPayment confirmed;
        if (DECLINED_CARD.equals(testPaymentMethod)) {
            confirmed = new GatewayPayment(paymentId, current.clientSecret(), Payment.Status.FAILED, DECLINED_LAST4);
        } else if (TEST_CARDS.containsKey(testPaymentMethod)) {
            confirmed = new GatewayPayment(paymentId, current.clientSecret(), Payment.Status.SUCCEEDED,
                    TEST_CARDS.get(testPaymentMethod));
        } else {
            throw ApiException.badRequest("Неизвестная тестовая карта: " + testPaymentMethod);
        }
        payments.put(paymentId, confirmed);
        return confirmed;
    }

    @Override
    public GatewayPayment refund(Payment refund, String paymentId) {
        String id = idsByKey.computeIfAbsent(refund.getIdempotencyKey(),
                key -> newId("re_emul_"));
        return new GatewayPayment(id, null, Payment.Status.SUCCEEDED, null);
    }

    @Override
    public Optional<String> paymentFromWebhook(String payload, String signature) {
        throw ApiException.notFound("Stripe webhook", MODE);
    }

    private static String newId(String prefix) {
        return prefix + UUID.randomUUID().toString().replace("-", "");
    }
}
