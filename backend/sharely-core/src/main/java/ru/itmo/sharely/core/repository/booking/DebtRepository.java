package ru.itmo.sharely.core.repository.booking;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class DebtRepository {

    private final JdbcClient jdbc;

    public Optional<Long> debtRental(long clientId) {
        return jdbc.sql("""
                        SELECT id FROM rental WHERE client_id = ?
                        ORDER BY (status = 'CLOSED') DESC, id DESC LIMIT 1""")
                .param(clientId)
                .query(Long.class)
                .optional();
    }

    public Optional<Long> pendingPaymentRental(long clientId, int holdMinutes) {
        return jdbc.sql("""
                        SELECT (e.payload ->> 'rental_id')::BIGINT FROM outbox_event e
                        LEFT JOIN payment p ON p.idempotency_key = 'outbox-' || e.id
                        WHERE e.target = 'PAYMENT' AND e.event_type = 'CREATE_PAYMENT'
                          AND e.payload ->> 'type' = 'DEBT' AND e.payload ->> 'client_id' = CAST(? AS TEXT)
                          AND COALESCE(p.status, 'PENDING') = 'PENDING'
                          AND e.created_at > NOW() - MAKE_INTERVAL(mins => ?)
                        ORDER BY e.id DESC LIMIT 1""")
                .params(clientId, holdMinutes)
                .query(Long.class)
                .optional();
    }

    public List<PaidDebt> paidUnsettled() {
        return jdbc.sql("""
                        SELECT p.id, p.rental_id, p.amount, p.idempotency_key FROM payment p
                        WHERE p.type = 'DEBT' AND p.status = 'SUCCEEDED'
                          AND NOT EXISTS (SELECT 1 FROM debt_payment d WHERE d.payment_id = p.id)
                        ORDER BY p.id""")
                .query((rs, row) -> new PaidDebt(rs.getLong("id"), rs.getLong("rental_id"), rs.getBigDecimal("amount"),
                        rs.getString("idempotency_key")))
                .list();
    }

    public void settled(long paymentId, long clientId, BigDecimal applied, BigDecimal refunded) {
        jdbc.sql("""
                        INSERT INTO debt_payment (payment_id, client_id, applied, refunded) VALUES (?, ?, ?, ?)
                        ON CONFLICT (payment_id) DO NOTHING""")
                .params(paymentId, clientId, applied, refunded)
                .update();
    }

    public record PaidDebt(long paymentId, long rentalId, BigDecimal amount, String idempotencyKey) {
    }
}
