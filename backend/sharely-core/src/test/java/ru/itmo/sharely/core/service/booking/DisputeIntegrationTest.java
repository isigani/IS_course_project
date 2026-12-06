package ru.itmo.sharely.core.service.booking;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;
import ru.itmo.sharely.core.RentalFlowTest;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DisputeIntegrationTest extends RentalFlowTest {

    private static final String CLIENT = "ilya.novikov@gmail.com";
    private static final long CLIENT_ID = 3;
    private static final String OTHER_CLIENT = "alina.v@yandex.ru";
    private static final String EMPLOYEE_POINT_1 = "ivanov@sharely.ru";
    private static final String TECHNICIAN_POINT_1 = "volkov@sharely.ru";
    private static final String MANAGER = "manager@sharely.ru";
    private static final long MANAGER_ID = 2;
    private static final long PLAYSTATION = 7;
    private static final long VACUUM = 1;
    private static final long DIRT = 1;
    private static final long BROKEN_GAMEPAD = 4;
    private static final long CRACKED_CASE = 5;
    private static final long BROKEN = 6;

    @BeforeEach
    @AfterEach
    void reset() {
        resetClients();
    }

    @Test
    void acceptedDisputeWritesOffDebtFirstAndRefundsTheRest() throws Exception {
        long rentalId = closedWithDamage(PLAYSTATION, BROKEN, CRACKED_CASE, BROKEN_GAMEPAD);
        assertThat(debt()).isEqualByComparingTo("2000");
        String client = login(CLIENT, SEED_PASSWORD);

        open(rentalId, client, "25000").andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("больше удержания")));
        jdbc.update("""
                UPDATE sharely_core.inspection SET started_at = NOW() - INTERVAL '16 days',
                                                   finished_at = NOW() - INTERVAL '15 days'
                WHERE rental_id = ?""", rentalId);
        open(rentalId, client, "8000").andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("истек")));
        jdbc.update("""
                UPDATE sharely_core.inspection SET started_at = NOW() - INTERVAL '1 hour', finished_at = NOW()
                WHERE rental_id = ?""", rentalId);

        long disputeId = body(open(rentalId, client, "8000")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.deposit").value(21000.00))
                .andExpect(jsonPath("$.deduction").value(23000.00))).get("id").asLong();
        open(rentalId, client, "100").andExpect(status().isConflict());
        perform(get(dispute(rentalId)), login(OTHER_CLIENT, SEED_PASSWORD)).andExpect(status().isNotFound());
        assertThat(jdbc.queryForList("""
                SELECT DISTINCT (payload ->> 'user_id')::BIGINT FROM sharely_core.outbox_event
                WHERE event_type = 'DISPUTE_OPENED' AND payload ->> 'dispute_id' = ?""", Long.class,
                String.valueOf(disputeId))).containsExactly(MANAGER_ID);

        String manager = login(MANAGER, SEED_PASSWORD);
        perform(get("/api/management/disputes"), manager)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.id == " + disputeId + ")].claimedAmount").value(8000.00));
        resolve(disputeId, login(EMPLOYEE_POINT_1, SEED_PASSWORD), accepted("8000")).andExpect(status().isForbidden());
        resolve(disputeId, manager, Map.of("accepted", false, "compensation", 100, "resolution", "Нет"))
                .andExpect(status().isBadRequest());
        resolve(disputeId, manager, accepted("9000")).andExpect(status().isConflict());
        resolve(disputeId, manager, accepted("8000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"))
                .andExpect(jsonPath("$.debtWrittenOff").value(2000.00))
                .andExpect(jsonPath("$.refund").value(6000.00));
        resolve(disputeId, manager, accepted("8000")).andExpect(status().isConflict());

        assertThat(debt()).isEqualByComparingTo("0");
        assertThat(outbox("PAYMENT", "REFUND_PAYMENT", rentalId)).containsEntry("amount", "6000.00");
        assertThat(outbox("NOTIFY", "DISPUTE_RESOLVED", rentalId).get("body").toString()).contains("удовлетворен");
        perform(get(dispute(rentalId)), client)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"))
                .andExpect(jsonPath("$.compensation").value(8000.00));
    }

    @Test
    void rejectedDisputeKeepsDeductionAndNotifiesClient() throws Exception {
        long rentalId = closedWithDamage(VACUUM, DIRT);
        long refunds = outboxCount("PAYMENT", "REFUND_PAYMENT", rentalId);
        long disputeId = body(open(rentalId, login(CLIENT, SEED_PASSWORD), "500")
                .andExpect(status().isCreated())).get("id").asLong();

        resolve(disputeId, login(MANAGER, SEED_PASSWORD), Map.of("accepted", false,
                "resolution", "На фото акта приема видно загрязнение"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.compensation").doesNotExist());

        assertThat(outboxCount("PAYMENT", "REFUND_PAYMENT", rentalId)).isEqualTo(refunds);
        assertThat(outbox("NOTIFY", "DISPUTE_RESOLVED", rentalId).get("body").toString())
                .contains("отклонен", "загрязнение");
    }

    private long closedWithDamage(long modelId, long... damagePriceIds) throws Exception {
        long rentalId = book(CLIENT, modelId, 1, 0, 0);
        pay(rentalId);
        String employee = login(EMPLOYEE_POINT_1, SEED_PASSWORD);
        issue(rentalId, employee, pickupCode(rentalId)).andExpect(status().isOk());
        giveBack(rentalId, employee).andExpect(status().isOk());
        String technician = login(TECHNICIAN_POINT_1, SEED_PASSWORD);
        long inspectionId = startInspection(rentalId, technician);
        for (long damagePriceId : damagePriceIds) {
            damage(inspectionId, technician, damagePriceId).andExpect(status().isCreated());
        }
        finish(inspectionId, technician, false).andExpect(status().isOk());
        assertThat(rentalStatus(rentalId)).isEqualTo("CLOSED");
        jdbc.update("UPDATE sharely_core.rental SET start_date = ?, end_date = ? WHERE id = ?",
                today.minusDays(10), today.minusDays(10), rentalId);
        return rentalId;
    }

    private ResultActions open(long rentalId, String token, String amount) throws Exception {
        return perform(post(dispute(rentalId)), token, Map.of("claimedAmount", new BigDecimal(amount),
                "reason", "На фото выдачи видно, что повреждение уже было"));
    }

    private ResultActions resolve(long disputeId, String token, Map<String, Object> request) throws Exception {
        return perform(post("/api/management/disputes/" + disputeId + "/resolve"), token, request);
    }

    private static Map<String, Object> accepted(String compensation) {
        return Map.of("accepted", true, "compensation", new BigDecimal(compensation),
                "resolution", "Повреждение видно на фото акта выдачи");
    }

    private static String dispute(long rentalId) {
        return "/api/bookings/" + rentalId + "/dispute";
    }

    private BigDecimal debt() {
        return jdbc.queryForObject("SELECT debt FROM sharely_core.client_profile WHERE id = ?", BigDecimal.class,
                CLIENT_ID);
    }
}
