package ru.itmo.sharely.payment.gateway;

import com.stripe.StripeClient;
import com.stripe.exception.CardException;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Charge;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.model.Refund;
import com.stripe.model.checkout.Session;
import com.stripe.net.RequestOptions;
import com.stripe.net.Webhook;
import com.stripe.param.PaymentIntentConfirmParams;
import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.param.PaymentIntentRetrieveParams;
import com.stripe.param.RefundCreateParams;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.itmo.sharely.common.ApiException;
import ru.itmo.sharely.payment.entity.Payment;

import java.math.BigDecimal;
import java.util.Optional;

@Slf4j
@RequiredArgsConstructor
public class StripePaymentGateway implements PaymentGateway {

    private static final String MODE = "stripe-test";
    private static final String PAYMENT_INTENT_EVENT = "payment_intent.";
    private static final String CHECKOUT_SESSION_EVENT = "checkout.session.";
    private static final String SESSION_PREFIX = "cs_";

    private final StripeClient client;
    private final StripeProperties properties;

    @Override
    public String mode() {
        return MODE;
    }

    @Override
    public GatewayPayment create(Payment payment) {
        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(minorUnits(payment.getAmount()))
                .setCurrency(properties.currency())
                .setDescription("Sharely, аренда №" + payment.getRentalId())
                .putMetadata("payment_id", String.valueOf(payment.getId()))
                .putMetadata("rental_id", String.valueOf(payment.getRentalId()))
                .putMetadata("type", payment.getType().name())
                .setAutomaticPaymentMethods(PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                        .setEnabled(true)
                        .setAllowRedirects(PaymentIntentCreateParams.AutomaticPaymentMethods.AllowRedirects.NEVER)
                        .build())
                .build();
        return call("create", () -> toPayment(client.v1().paymentIntents()
                .create(params, idempotent(payment.getIdempotencyKey()))));
    }

    @Override
    public GatewayPayment retrieve(String paymentId) {
        if (paymentId.startsWith(SESSION_PREFIX)) {
            return call("retrieve-session", () -> fromSession(client.v1().checkout().sessions().retrieve(paymentId)));
        }
        return call("retrieve", () -> toPayment(fetch(paymentId)));
    }

    @Override
    public CheckoutSession checkoutSession(Payment payment, String successUrl, String cancelUrl) {
        String description = "Sharely, аренда №" + payment.getRentalId();
        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(successUrl)
                .setCancelUrl(cancelUrl)
                .setClientReferenceId(String.valueOf(payment.getId()))
                .putMetadata("payment_id", String.valueOf(payment.getId()))
                .putMetadata("rental_id", String.valueOf(payment.getRentalId()))
                .putMetadata("type", payment.getType().name())
                .setPaymentIntentData(SessionCreateParams.PaymentIntentData.builder()
                        .setDescription(description)
                        .putMetadata("payment_id", String.valueOf(payment.getId()))
                        .putMetadata("rental_id", String.valueOf(payment.getRentalId()))
                        .putMetadata("type", payment.getType().name())
                        .build())
                .addLineItem(SessionCreateParams.LineItem.builder()
                        .setQuantity(1L)
                        .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                                .setCurrency(properties.currency())
                                .setUnitAmount(minorUnits(payment.getAmount()))
                                .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                        .setName(description)
                                        .build())
                                .build())
                        .build())
                .build();
        try {
            Session session = client.v1().checkout().sessions().create(params);
            return new CheckoutSession(session.getId(), session.getUrl(), Payment.Status.PENDING);
        } catch (StripeException e) {
            log.atError()
                    .addKeyValue("operation", "checkout-session")
                    .addKeyValue("stripeCode", e.getCode())
                    .addKeyValue("stripeRequestId", e.getRequestId())
                    .log("Ошибка вызова Stripe");
            throw new PaymentGatewayException("Ошибка платежного шлюза: " + e.getMessage());
        }
    }

    @Override
    public void cancel(String paymentId) {
        try {
            if (paymentId.startsWith(SESSION_PREFIX)) {
                client.v1().checkout().sessions().expire(paymentId);
            } else {
                client.v1().paymentIntents().cancel(paymentId);
            }
        } catch (StripeException e) {

            log.atWarn()
                    .addKeyValue("stripePaymentId", paymentId)
                    .addKeyValue("stripeCode", e.getCode())
                    .log("Stripe не отменил платеж");
        }
    }

    private GatewayPayment fromSession(Session session) throws StripeException {
        if (session.getPaymentIntent() != null) {
            return toPayment(fetch(session.getPaymentIntent()));
        }
        Payment.Status status = "expired".equals(session.getStatus()) ? Payment.Status.FAILED : Payment.Status.PENDING;
        return new GatewayPayment(session.getId(), null, status, null);
    }

    @Override
    public GatewayPayment confirmWithTestCard(String paymentId, String testPaymentMethod) {
        return call("confirm", () -> {
            try {
                client.v1().paymentIntents().confirm(paymentId,
                        PaymentIntentConfirmParams.builder().setPaymentMethod(testPaymentMethod).build());
            } catch (CardException e) {
                log.atWarn()
                        .addKeyValue("stripePaymentId", paymentId)
                        .addKeyValue("declineCode", e.getDeclineCode())
                        .log("Банк отклонил тестовую карту");
            }
            return toPayment(fetch(paymentId));
        });
    }

    @Override
    public GatewayPayment refund(Payment refund, String paymentId) {
        RefundCreateParams params = RefundCreateParams.builder()
                .setPaymentIntent(paymentId)
                .setAmount(minorUnits(refund.getAmount()))
                .putMetadata("payment_id", String.valueOf(refund.getId()))
                .putMetadata("rental_id", String.valueOf(refund.getRentalId()))
                .build();
        return call("refund", () -> {
            Refund result = client.v1().refunds().create(params, idempotent(refund.getIdempotencyKey()));
            return new GatewayPayment(result.getId(), null, refundStatus(result.getStatus()), null);
        });
    }

    @Override
    public Optional<String> paymentFromWebhook(String payload, String signature) {
        if (!properties.webhookEnabled()) {
            throw ApiException.notFound("Stripe webhook", "STRIPE_WEBHOOK_SECRET");
        }
        Event event;
        try {
            event = Webhook.constructEvent(payload, signature, properties.webhookSecret());
        } catch (SignatureVerificationException e) {
            throw ApiException.badRequest("Неверная подпись webhook Stripe");
        }
        log.atInfo()
                .addKeyValue("stripeEventId", event.getId())
                .addKeyValue("stripeEventType", event.getType())
                .log("Получено событие Stripe");
        if (event.getType().startsWith(CHECKOUT_SESSION_EVENT)) {

            return event.getDataObjectDeserializer().getObject()
                    .filter(Session.class::isInstance)
                    .map(object -> ((Session) object).getId());
        }
        if (!event.getType().startsWith(PAYMENT_INTENT_EVENT)) {
            return Optional.empty();
        }
        return event.getDataObjectDeserializer().getObject()
                .filter(PaymentIntent.class::isInstance)
                .map(object -> ((PaymentIntent) object).getId());
    }

    private PaymentIntent fetch(String paymentId) throws StripeException {
        return client.v1().paymentIntents().retrieve(paymentId,
                PaymentIntentRetrieveParams.builder().addExpand("latest_charge").build());
    }

    private static GatewayPayment toPayment(PaymentIntent intent) {
        return new GatewayPayment(intent.getId(), intent.getClientSecret(), intentStatus(intent), cardLast4(intent));
    }

    private static Payment.Status intentStatus(PaymentIntent intent) {
        return switch (intent.getStatus()) {
            case "succeeded" -> Payment.Status.SUCCEEDED;
            case "canceled" -> Payment.Status.FAILED;
            case "requires_payment_method" -> intent.getLastPaymentError() != null
                    ? Payment.Status.FAILED : Payment.Status.PENDING;
            default -> Payment.Status.PENDING;
        };
    }

    private static Payment.Status refundStatus(String status) {
        return switch (status) {
            case "succeeded" -> Payment.Status.SUCCEEDED;
            case "failed", "canceled" -> Payment.Status.FAILED;
            default -> Payment.Status.PENDING;
        };
    }

    private static String cardLast4(PaymentIntent intent) {
        Charge charge = intent.getLatestChargeObject();
        if (charge == null || charge.getPaymentMethodDetails() == null
                || charge.getPaymentMethodDetails().getCard() == null) {
            return null;
        }
        return charge.getPaymentMethodDetails().getCard().getLast4();
    }

    private static long minorUnits(BigDecimal amount) {
        return amount.movePointRight(2).longValueExact();
    }

    private static RequestOptions idempotent(String key) {
        return RequestOptions.builder().setIdempotencyKey(key).build();
    }

    private static GatewayPayment call(String operation, StripeCall call) {
        try {
            return call.execute();
        } catch (StripeException e) {
            log.atError()
                    .addKeyValue("operation", operation)
                    .addKeyValue("stripeCode", e.getCode())
                    .addKeyValue("stripeRequestId", e.getRequestId())
                    .addKeyValue("httpStatus", e.getStatusCode())
                    .log("Ошибка вызова Stripe");
            throw new PaymentGatewayException("Ошибка платежного шлюза: " + e.getMessage());
        }
    }

    @FunctionalInterface
    private interface StripeCall {

        GatewayPayment execute() throws StripeException;
    }
}
