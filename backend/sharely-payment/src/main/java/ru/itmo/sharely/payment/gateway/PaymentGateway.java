package ru.itmo.sharely.payment.gateway;

import ru.itmo.sharely.payment.entity.Payment;

import java.util.Optional;

public interface PaymentGateway {

    String mode();

    GatewayPayment create(Payment payment);

    GatewayPayment retrieve(String paymentId);

    GatewayPayment confirmWithTestCard(String paymentId, String testPaymentMethod);

    GatewayPayment refund(Payment refund, String paymentId);

    Optional<String> paymentFromWebhook(String payload, String signature);

    default CheckoutSession checkoutSession(Payment payment, String successUrl, String cancelUrl) {
        throw new PaymentGatewayException("Страница оплаты Stripe доступна только с ключами Stripe (режим stripe-test)");
    }

    default void cancel(String paymentId) {
    }

    record CheckoutSession(String sessionId, String url, Payment.Status status) {
    }
}
