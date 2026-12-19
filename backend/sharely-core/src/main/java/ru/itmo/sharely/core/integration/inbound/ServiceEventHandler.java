package ru.itmo.sharely.core.integration.inbound;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import ru.itmo.sharely.common.events.EventHandler;
import ru.itmo.sharely.common.events.IncomingEvent;

import java.time.OffsetDateTime;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class ServiceEventHandler implements EventHandler {

    public static final String PAYMENT_STATUS = "PAYMENT_STATUS";
    public static final String CLIENT_RATING = "CLIENT_RATING";
    public static final String REVIEW_SYNC = "REVIEW_SYNC";
    private static final Set<String> TYPES = Set.of(PAYMENT_STATUS, CLIENT_RATING, REVIEW_SYNC);

    private final JdbcClient jdbc;

    @Override
    public boolean supports(String type) {
        return TYPES.contains(type);
    }

    @Override
    public void handle(IncomingEvent event) {
        switch (event.type()) {
            case PAYMENT_STATUS -> payment(event);
            case CLIENT_RATING -> rating(event);
            case REVIEW_SYNC -> review(event);
            default -> throw EventHandler.rejected("Неизвестный тип события: " + event.type());
        }
    }

    private void payment(IncomingEvent e) {
        Long refundOf = e.payload().get("refund_of_id") == null ? null : e.number("refund_of_id");
        jdbc.sql("""
                        INSERT INTO payment (id, rental_id, type, amount, status, refund_of_id, stripe_payment_id,
                                             idempotency_key, card_last4, created_at)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, CAST(? AS TIMESTAMPTZ))
                        ON CONFLICT (id) DO UPDATE
                        SET status = EXCLUDED.status,
                            stripe_payment_id = EXCLUDED.stripe_payment_id,
                            card_last4 = COALESCE(EXCLUDED.card_last4, payment.card_last4)""")
                .params(e.number("id"), e.number("rental_id"), e.text("type"), e.decimal("amount"),
                        e.text("status"), refundOf, e.text("stripe_payment_id", null),
                        e.text("idempotency_key"), e.text("card_last4", null),
                        e.text("created_at", OffsetDateTime.now().toString()))
                .update();
    }

    private void rating(IncomingEvent e) {
        int updated = jdbc.sql("UPDATE client_profile SET rating = ? WHERE id = ?")
                .params(e.number("rating"), e.number("client_id"))
                .update();
        if (updated == 0) {
            throw EventHandler.rejected("Клиент не найден: " + e.number("client_id"));
        }
    }

    private void review(IncomingEvent e) {
        jdbc.sql("""
                        INSERT INTO review (id, rental_id, score, text, hidden, created_at)
                        VALUES (?, ?, ?, ?, ?, CAST(? AS TIMESTAMPTZ))
                        ON CONFLICT (id) DO UPDATE
                        SET score = EXCLUDED.score, text = EXCLUDED.text, hidden = EXCLUDED.hidden""")
                .params(e.number("id"), e.number("rental_id"), e.number("score"), e.text("text", null),
                        Boolean.TRUE.equals(e.payload().get("hidden")),
                        e.text("created_at", OffsetDateTime.now().toString()))
                .update();
    }
}
