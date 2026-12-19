package ru.itmo.sharely.payment.service.checkout;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import ru.itmo.sharely.common.events.OutgoingEvents;
import ru.itmo.sharely.payment.entity.Payment;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class PaymentSync {

    public static final String PAYMENT_STATUS = "PAYMENT_STATUS";

    private final ObjectProvider<OutgoingEvents> events;

    public void changed(Payment payment) {
        OutgoingEvents outgoing = events.getIfAvailable();
        if (outgoing == null) {
            return;
        }
        Map<String, Object> payload = new HashMap<>();
        payload.put("id", payment.getId());
        payload.put("rental_id", payment.getRentalId());
        payload.put("type", payment.getType().name());
        payload.put("amount", payment.getAmount());
        payload.put("status", payment.getStatus().name());
        payload.put("refund_of_id", payment.getRefundOf() != null ? payment.getRefundOf().getId() : null);
        payload.put("stripe_payment_id", payment.getStripePaymentId());
        payload.put("idempotency_key", payment.getIdempotencyKey());
        payload.put("card_last4", payment.getCardLast4());
        OffsetDateTime created = payment.getCreatedAt() != null ? payment.getCreatedAt() : OffsetDateTime.now();
        payload.put("created_at", created.toString());
        outgoing.publish(PAYMENT_STATUS, payload);
    }
}
