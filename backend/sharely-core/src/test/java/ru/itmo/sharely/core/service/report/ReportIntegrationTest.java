package ru.itmo.sharely.core.service.report;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import ru.itmo.sharely.core.IntegrationTest;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ReportIntegrationTest extends IntegrationTest {

    private static final String MANAGER = "manager@sharely.ru";
    private static final String EMPLOYEE = "ivanov@sharely.ru";

    private final LocalDate today = LocalDate.now();

    @Test
    void revenueMatchesSucceededPaymentsMinusRefunds() throws Exception {
        LocalDate from = today.minusDays(365);
        JsonNode report = body(perform(get("/api/management/reports/revenue")
                .param("from", from.toString()).param("to", today.toString()), login(MANAGER, SEED_PASSWORD))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.from").value(from.toString())));
        BigDecimal net = BigDecimal.ZERO;
        for (JsonNode row : report.get("rows")) {
            BigDecimal rowNet = row.get("net").decimalValue();
            assertThat(rowNet).isEqualByComparingTo(row.get("received").decimalValue()
                    .subtract(row.get("refunded").decimalValue()));
            net = net.add(rowNet);
        }
        assertThat(net).isEqualByComparingTo(jdbc.queryForObject("""
                SELECT COALESCE(SUM(CASE WHEN type = 'REFUND' THEN -amount ELSE amount END), 0)
                FROM payment
                WHERE status = 'SUCCEEDED' AND created_at >= ? AND created_at < ?""", BigDecimal.class,
                from, today.plusDays(1)));
    }

    @Test
    void utilizationDamagesAndOverdueReportsAreBuiltFromDatabase() throws Exception {
        String manager = login(MANAGER, SEED_PASSWORD);
        JsonNode utilization = body(perform(get("/api/management/reports/utilization"), manager)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.from").value(today.minusDays(29).toString())));
        assertThat(utilization.get("rows").size()).isEqualTo(jdbc.queryForObject("""
                SELECT COUNT(DISTINCT (point_id, model_id)) FROM equipment_unit
                WHERE status NOT IN ('WRITTEN_OFF', 'SOLD')""", Integer.class));
        utilization.get("rows").forEach(row -> assertThat(row.get("utilization").decimalValue())
                .isBetween(BigDecimal.ZERO, new BigDecimal("100")));

        JsonNode damages = body(perform(get("/api/management/reports/damages")
                .param("from", today.minusDays(365).toString()), manager).andExpect(status().isOk()));
        assertThat(damages.get("rows")).isNotEmpty();
        assertThat(damages.findValues("damageAmount").stream().anyMatch(v -> v.decimalValue().signum() > 0)).isTrue();

        JsonNode overdue = body(perform(get("/api/management/reports/overdue"), manager).andExpect(status().isOk()));
        assertThat(overdue.size()).isEqualTo(jdbc.queryForObject(
                "SELECT COUNT(*) FROM rental WHERE status = 'OVERDUE'", Integer.class));
        overdue.forEach(row -> assertThat(row.get("overdueDays").asInt()).isPositive());
    }

    @Test
    void reportsAreForManagementWithValidPeriod() throws Exception {
        String manager = login(MANAGER, SEED_PASSWORD);
        perform(get("/api/management/reports/revenue"), login(EMPLOYEE, SEED_PASSWORD))
                .andExpect(status().isForbidden());
        perform(get("/api/management/reports/revenue").param("from", today.toString())
                .param("to", today.minusDays(1).toString()), manager).andExpect(status().isBadRequest());
        perform(get("/api/management/reports/damages").param("from", today.minusDays(400).toString()), manager)
                .andExpect(status().isBadRequest());
        perform(get("/api/management/reports/utilization").param("from", "вчера"), manager)
                .andExpect(status().isBadRequest());
    }
}
