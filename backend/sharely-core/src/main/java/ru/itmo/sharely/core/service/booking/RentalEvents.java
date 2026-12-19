package ru.itmo.sharely.core.service.booking;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.itmo.sharely.core.entity.system.OutboxEvent;
import ru.itmo.sharely.core.entity.rental.Rental;
import ru.itmo.sharely.core.service.system.OutboxPublisher;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class RentalEvents {

    public static final String CREATE_PAYMENT = "CREATE_PAYMENT";
    public static final String REFUND_PAYMENT = "REFUND_PAYMENT";
    public static final String CANCEL_PAYMENT = "CANCEL_PAYMENT";
    public static final String RENT = "RENT";
    public static final String EXTENSION = "EXTENSION";
    public static final String BUYOUT = "BUYOUT";

    private final OutboxPublisher outbox;

    public void requestPayment(Rental rental, String type, BigDecimal amount, Map<String, Object> extra) {
        Map<String, Object> payload = new HashMap<>(extra);
        payload.put("rental_id", rental.getId());
        payload.put("user_id", rental.getClient().getUser().getId());
        payload.put("amount", amount);
        payload.put("type", type);
        outbox.publish(OutboxEvent.Target.PAYMENT, CREATE_PAYMENT, payload);
        log(rental, "Запрошена оплата", type, amount);
    }

    public void refund(Rental rental, BigDecimal amount) {
        refund(rental, amount, RENT, Map.of());
    }

    public void refund(Rental rental, BigDecimal amount, String ofType, Map<String, Object> extra) {
        if (amount.signum() <= 0) {
            return;
        }
        Map<String, Object> payload = new HashMap<>(extra);
        payload.put("rental_id", rental.getId());
        payload.put("user_id", rental.getClient().getUser().getId());
        payload.put("amount", amount);
        payload.put("of_type", ofType);
        outbox.publish(OutboxEvent.Target.PAYMENT, REFUND_PAYMENT, payload);
        log(rental, "Запрошен возврат денег", ofType, amount);
    }

    public void cancelPayment(Rental rental, String type) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("rental_id", rental.getId());
        payload.put("user_id", rental.getClient().getUser().getId());
        payload.put("type", type);
        outbox.publish(OutboxEvent.Target.PAYMENT, CANCEL_PAYMENT, payload);
        log.atInfo().addKeyValue("rentalId", rental.getId()).addKeyValue("paymentType", type)
                .log("Запрошена отмена неоплаченного платежа");
    }

    public void cancelPayment(Rental rental, String type, String idempotencyKey) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("rental_id", rental.getId());
        payload.put("user_id", rental.getClient().getUser().getId());
        payload.put("type", type);
        payload.put("idempotency_key", idempotencyKey);
        outbox.publish(OutboxEvent.Target.PAYMENT, CANCEL_PAYMENT, payload);
        log.atInfo().addKeyValue("rentalId", rental.getId()).addKeyValue("paymentType", type)
                .addKeyValue("idempotencyKey", idempotencyKey)
                .log("Запрошена отмена неоплаченного платежа");
    }

    public void rating(Rental rental, String eventType, int days) {
        outbox.rating(rental, eventType, days);
    }

    public void rating(Rental rental, String eventType) {
        rating(rental, eventType, 1);
    }

    public void rentalClosed(Rental rental) {
        outbox.rentalClosed(rental);
    }

    public void clientSync(Rental rental) {
        outbox.clientSync(rental.getClient());
    }

    public void notifyClient(Rental rental, String type, String title, String body) {
        notifyClient(rental, type, title, body, Map.of());
    }

    public void notifyClient(Rental rental, String type, String title, String body, Map<String, Object> extra) {
        outbox.notify(rental.getClient().getUser().getId(), type, title, body, withRental(rental, extra));
    }

    public void notifyUsers(List<Long> userIds, Rental rental, String type, String title, String body,
                            Map<String, Object> extra) {
        outbox.notifyAll(userIds, type, title, body, withRental(rental, extra));
    }

    private static Map<String, Object> withRental(Rental rental, Map<String, Object> extra) {
        Map<String, Object> payload = new HashMap<>(extra);
        payload.put("rental_id", rental.getId());
        return payload;
    }

    private static void log(Rental rental, String message, String type, BigDecimal amount) {
        log.atInfo()
                .addKeyValue("rentalId", rental.getId())
                .addKeyValue("status", rental.getStatus())
                .addKeyValue("paymentType", type)
                .addKeyValue("amount", amount)
                .log(message);
    }
}
