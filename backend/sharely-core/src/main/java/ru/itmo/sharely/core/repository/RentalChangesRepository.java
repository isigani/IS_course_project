package ru.itmo.sharely.core.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class RentalChangesRepository {

    private static final String EXTENSION_EVENTS = """
            FROM sharely_core.outbox_event e
            JOIN sharely_core.rental r ON r.id = (e.payload ->> 'rental_id')::BIGINT
            LEFT JOIN sharely_payment.payment p ON p.idempotency_key = 'outbox-' || e.id
            WHERE e.target = 'PAYMENT' AND e.event_type = 'CREATE_PAYMENT' AND e.payload ->> 'type' = 'EXTENSION'
              AND (e.payload ->> 'end_date')::DATE > r.end_date
              AND NOT EXISTS (SELECT 1 FROM sharely_core.outbox_event x
                              WHERE x.event_type = 'REFUND_PAYMENT'
                                AND x.payload ->> 'extension_event' = e.id::TEXT)
            """;

    private final JdbcClient jdbc;

    public boolean unitBusy(long unitId, long rentalId, LocalDate start, LocalDate end) {
        return jdbc.sql("""
                        SELECT EXISTS (SELECT 1 FROM sharely_core.rental r
                                       WHERE r.unit_id = ? AND r.id <> ?
                                         AND r.status NOT IN ('CANCELLED', 'NO_SHOW')
                                         AND r.start_date <= CAST(? AS DATE) + 1
                                         AND r.end_date + 1 >= CAST(? AS DATE))""")
                .params(unitId, rentalId, end, start)
                .query(Boolean.class)
                .single();
    }

    public boolean courierReturnRequested(long rentalId) {
        return jdbc.sql("""
                        SELECT EXISTS (SELECT 1 FROM sharely_core.outbox_event e
                                       WHERE e.target = 'NOTIFY' AND e.event_type = 'COURIER_RETURN'
                                         AND e.payload ->> 'rental_id' = CAST(? AS TEXT))""")
                .param(rentalId)
                .query(Boolean.class)
                .single();
    }

    public boolean extensionPending(long rentalId, int holdMinutes) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 " + EXTENSION_EVENTS + """
                          AND r.id = ? AND COALESCE(p.status, 'PENDING') <> 'FAILED'
                          AND e.created_at > NOW() - MAKE_INTERVAL(mins => ?))""")
                .params(rentalId, holdMinutes)
                .query(Boolean.class)
                .single();
    }

    public List<PaidExtension> paidExtensions() {
        return jdbc.sql("SELECT r.id AS rental_id, e.id AS event_id, (e.payload ->> 'end_date')::DATE AS end_date, "
                        + "p.amount " + EXTENSION_EVENTS + " AND p.status = 'SUCCEEDED' ORDER BY e.id")
                .query((rs, row) -> new PaidExtension(rs.getLong("rental_id"), rs.getLong("event_id"),
                        rs.getObject("end_date", LocalDate.class), rs.getBigDecimal("amount")))
                .list();
    }

    public List<Long> paidPendingBuyouts() {
        return jdbc.sql("""
                        SELECT b.id FROM sharely_core.buyout b
                        WHERE b.status = 'PENDING'
                          AND EXISTS (SELECT 1 FROM sharely_payment.payment p
                                      WHERE p.rental_id = b.rental_id AND p.type = 'BUYOUT'
                                        AND p.status = 'SUCCEEDED')
                        ORDER BY b.id""")
                .query(Long.class)
                .list();
    }

    public boolean buyoutPaymentInProgress(long rentalId) {
        return jdbc.sql("""
                        SELECT EXISTS (SELECT 1 FROM sharely_payment.payment p
                                       WHERE p.rental_id = ? AND p.type = 'BUYOUT'
                                         AND p.status IN ('PENDING', 'SUCCEEDED'))""")
                .param(rentalId)
                .query(Boolean.class)
                .single();
    }

    public record PaidExtension(long rentalId, long eventId, LocalDate endDate, BigDecimal amount) {
    }
}
