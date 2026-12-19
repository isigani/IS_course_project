package ru.itmo.sharely.core.service.user;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.itmo.sharely.core.RentalFlowTest;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DebtIntegrationTest extends RentalFlowTest {

    private static final String CLIENT = "ilya.novikov@gmail.com";
    private static final long CLIENT_ID = 3;

    @BeforeEach
    void setUp() {
        resetClients();
        jdbc.update("""
                UPDATE outbox_event SET payload = payload - 'client_id'
                WHERE event_type = 'CREATE_PAYMENT' AND payload ->> 'type' = 'DEBT'""");
    }

    @Test
    void clientPaysDebtAndItIsSettledOnce() throws Exception {
        setDebt(1500);
        String token = login(CLIENT, SEED_PASSWORD);

        perform(get("/api/profile/debt"), token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.debt").value(1500.0))
                .andExpect(jsonPath("$.paymentPending").value(false));

        JsonNode requested = body(perform(post("/api/profile/debt/pay"), token).andExpect(status().isOk()));
        long rentalId = requested.get("rentalId").asLong();
        assertThat(requested.get("paymentPending").asBoolean()).isTrue();

        perform(post("/api/profile/debt/pay"), token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rentalId").value(rentalId));
        long eventId = jdbc.queryForObject("""
                SELECT id FROM outbox_event
                WHERE event_type = 'CREATE_PAYMENT' AND payload ->> 'type' = 'DEBT'
                  AND payload ->> 'client_id' = ?""", Long.class, String.valueOf(CLIENT_ID));

        paid(rentalId, eventId, 1500);
        automation.settlePaidDebts();
        automation.settlePaidDebts();

        assertThat(debt()).isEqualByComparingTo("0");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM debt_payment WHERE client_id = ?", Long.class,
                CLIENT_ID)).isEqualTo(1);
    }

    @Test
    void overpaymentIsRefunded() throws Exception {
        setDebt(1000);
        String token = login(CLIENT, SEED_PASSWORD);
        long rentalId = body(perform(post("/api/profile/debt/pay"), token).andExpect(status().isOk()))
                .get("rentalId").asLong();
        long eventId = jdbc.queryForObject("""
                SELECT MAX(id) FROM outbox_event
                WHERE event_type = 'CREATE_PAYMENT' AND payload ->> 'type' = 'DEBT'""", Long.class);
        setDebt(400);

        paid(rentalId, eventId, 1000);
        automation.settlePaidDebts();

        assertThat(debt()).isEqualByComparingTo("0");
        assertThat(jdbc.queryForObject("""
                SELECT (payload ->> 'amount')::NUMERIC FROM outbox_event
                WHERE event_type = 'REFUND_PAYMENT' AND payload ->> 'of_type' = 'DEBT'
                ORDER BY id DESC LIMIT 1""", BigDecimal.class)).isEqualByComparingTo("600");
    }

    @Test
    void noDebtMeansNothingToPay() throws Exception {
        perform(post("/api/profile/debt/pay"), login(CLIENT, SEED_PASSWORD)).andExpect(status().isConflict());
    }

    private void paid(long rentalId, long eventId, int amount) {
        jdbc.update("""
                INSERT INTO payment (rental_id, type, amount, status, stripe_payment_id, idempotency_key)
                VALUES (?, 'DEBT', ?, 'SUCCEEDED', ?, ?)""",
                rentalId, amount, "pi_debt_" + eventId, "outbox-" + eventId);
    }

    private void setDebt(int amount) {
        jdbc.update("UPDATE client_profile SET debt = ? WHERE id = ?", amount, CLIENT_ID);
    }

    private BigDecimal debt() {
        return jdbc.queryForObject("SELECT debt FROM client_profile WHERE id = ?", BigDecimal.class, CLIENT_ID);
    }
}
