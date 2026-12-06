package ru.itmo.sharely.core;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.ResultActions;
import ru.itmo.sharely.core.service.booking.RentalAutomation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public abstract class RentalFlowTest extends IntegrationTest {

    @Autowired
    protected RentalAutomation automation;

    protected final LocalDate today = LocalDate.now();

    protected void resetClients() {
        jdbc.update("""
                UPDATE sharely_core.rental SET status = 'CANCELLED'
                WHERE client_id IN (3, 8) AND id > 107 AND status IN ('AWAITING_PAYMENT', 'CONFIRMED')""");
        jdbc.update("""
                UPDATE sharely_core.rental SET status = 'CLOSED'
                WHERE client_id IN (3, 8) AND id > 107 AND status IN ('ACTIVE', 'OVERDUE', 'INSPECTION')""");
        jdbc.update("""
                UPDATE sharely_core.client_profile SET rating = 70, debt = 0, booking_blocked_until = NULL
                WHERE id IN (3, 8)""");
        jdbc.update("""
                UPDATE sharely_core.equipment_unit SET status = 'READY'
                WHERE status IN ('RENTED', 'INSPECTION', 'REPAIR', 'SOLD')
                  AND id IN (SELECT unit_id FROM sharely_core.rental WHERE id > 107 AND client_id IN (3, 8))""");
    }

    protected long book(String client, long modelId, long pointId, int startOffset, int endOffset) throws Exception {
        return body(perform(post("/api/bookings"), login(client, SEED_PASSWORD),
                request(modelId, pointId, startOffset, endOffset)).andExpect(status().isCreated()))
                .at("/booking/id").asLong();
    }

    protected Map<String, Object> request(long modelId, long pointId, int startOffset, int endOffset) {
        return Map.of("modelId", modelId, "pointId", pointId, "startDate", today.plusDays(startOffset),
                "endDate", today.plusDays(endOffset), "deliveryType", "PICKUP");
    }

    protected BigDecimal pay(long rentalId) {
        BigDecimal amount = jdbc.queryForObject(
                "SELECT rent_amount + deposit_amount FROM sharely_core.rental WHERE id = ?", BigDecimal.class, rentalId);
        insertPayment(rentalId, amount);
        automation.confirmPaid();
        assertThat(rentalStatus(rentalId)).isEqualTo("CONFIRMED");
        return amount;
    }

    protected void insertPayment(long rentalId, BigDecimal amount) {
        jdbc.update("""
                INSERT INTO sharely_payment.payment (rental_id, type, amount, status, stripe_payment_id, idempotency_key)
                VALUES (?, 'RENT', ?, 'SUCCEEDED', ?, ?)""", rentalId, amount, "pi_t_" + rentalId, "t-" + rentalId);
    }

    protected String pickupCode(long rentalId) {
        return jdbc.queryForObject("SELECT pickup_code FROM sharely_core.rental WHERE id = ?", String.class, rentalId);
    }

    protected ResultActions issue(long rentalId, String token, String code) throws Exception {
        return perform(post("/api/operations/rentals/" + rentalId + "/issue"), token, Map.of(
                "clientCode", code, "completeness", "Полная комплектация", "photoUrls", List.of("/uploads/i1.jpg")));
    }

    protected ResultActions giveBack(long rentalId, String token) throws Exception {
        return perform(post("/api/operations/rentals/" + rentalId + "/return"), token,
                Map.of("completeness", "Полная комплектация"));
    }

    protected long startInspection(long rentalId, String token) throws Exception {
        return body(perform(post("/api/operations/rentals/" + rentalId + "/inspection"), token)
                .andExpect(status().isCreated())).get("id").asLong();
    }

    protected ResultActions damage(long inspectionId, String token, long priceId) throws Exception {
        return perform(post("/api/operations/inspections/" + inspectionId + "/damages"), token, Map.of(
                "damagePriceId", priceId, "quantity", 1, "photoUrl", "/uploads/d" + priceId + ".jpg"));
    }

    protected ResultActions finish(long inspectionId, String token, boolean sendToRepair) throws Exception {
        return perform(post("/api/operations/inspections/" + inspectionId + "/finish"), token,
                Map.of("sanitized", true, "sendToRepair", sendToRepair));
    }

    protected String rentalStatus(long rentalId) {
        return jdbc.queryForObject("SELECT status FROM sharely_core.rental WHERE id = ?", String.class, rentalId);
    }

    protected String unitStatus(long rentalId) {
        return jdbc.queryForObject("""
                SELECT u.status FROM sharely_core.equipment_unit u
                JOIN sharely_core.rental r ON r.unit_id = u.id WHERE r.id = ?""", String.class, rentalId);
    }

    protected Map<String, Object> outbox(String target, String type, long rentalId) {
        return jdbc.queryForObject("""
                SELECT payload::text FROM sharely_core.outbox_event
                WHERE target = ? AND event_type = ? AND payload ->> 'rental_id' = ?
                ORDER BY id DESC LIMIT 1""", (rs, row) -> {
            try {
                Map<String, Object> map = json.readValue(rs.getString(1), Map.class);
                map.replaceAll((k, v) -> v instanceof Number n ? new BigDecimal(n.toString()).setScale(
                        k.equals("amount") ? 2 : 0, RoundingMode.HALF_UP).toPlainString() : v);
                return map;
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }, target, type, String.valueOf(rentalId));
    }

    protected long outboxCount(String target, String type, long rentalId) {
        return jdbc.queryForObject("""
                SELECT COUNT(*) FROM sharely_core.outbox_event
                WHERE target = ? AND event_type = ? AND payload ->> 'rental_id' = ?""", Long.class,
                target, type, String.valueOf(rentalId));
    }
}
