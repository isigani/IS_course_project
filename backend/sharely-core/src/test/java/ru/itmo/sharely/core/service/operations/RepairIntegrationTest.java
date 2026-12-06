package ru.itmo.sharely.core.service.operations;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;
import ru.itmo.sharely.core.IntegrationTest;

import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RepairIntegrationTest extends IntegrationTest {

    private static final long UNIT = 19;
    private static final String TECHNICIAN_POINTS_1_2 = "volkov@sharely.ru";
    private static final String TECHNICIAN_POINT_3 = "orlova@sharely.ru";
    private static final String EMPLOYEE_POINT_1 = "ivanov@sharely.ru";
    private static final long MANAGER_ID = 2;

    @BeforeEach
    @AfterEach
    void reset() {
        jdbc.update("""
                UPDATE sharely_core.repair SET returned_by = 6, returned_at = NOW(), cost = 0, work_done = 'Тест'
                WHERE unit_id = ? AND returned_at IS NULL""", UNIT);
        jdbc.update("""
                UPDATE sharely_core.rental SET status = 'CANCELLED'
                WHERE unit_id = ? AND id > 107 AND status = 'CONFIRMED'""", UNIT);
        jdbc.update("UPDATE sharely_core.equipment_unit SET status = 'READY' WHERE id = ?", UNIT);
    }

    @Test
    void technicianSendsUnitToRepairAndReturnsItToFleet() throws Exception {
        LocalDate start = LocalDate.now().plusDays(30);
        long bookingId = jdbc.queryForObject("""
                INSERT INTO sharely_core.rental (client_id, unit_id, point_id, start_date, end_date, delivery_type,
                                                 rent_amount, deposit_amount, status, pickup_code)
                VALUES (1, ?, 1, ?, ?, 'PICKUP', 1500, 30000, 'CONFIRMED', '551203') RETURNING id""", Long.class,
                UNIT, start, start);
        String technician = login(TECHNICIAN_POINTS_1_2, SEED_PASSWORD);
        String otherPoint = login(TECHNICIAN_POINT_3, SEED_PASSWORD);

        send(login(EMPLOYEE_POINT_1, SEED_PASSWORD)).andExpect(status().isForbidden());
        send(otherPoint).andExpect(status().isForbidden());
        long repairId = body(send(technician)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.unitStatus").value("REPAIR"))
                .andExpect(jsonPath("$.affectedRentals[0]").value(bookingId))).get("id").asLong();
        send(technician).andExpect(status().isConflict());
        assertThat(unitStatus()).isEqualTo("REPAIR");
        assertThat(jdbc.queryForList("""
                SELECT DISTINCT (payload ->> 'user_id')::BIGINT FROM sharely_core.outbox_event
                WHERE event_type = 'REPAIR_BOOKINGS' AND payload ->> 'unit_id' = ?""", Long.class,
                String.valueOf(UNIT))).containsExactly(MANAGER_ID);

        perform(get("/api/operations/repairs"), technician)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + repairId + ")].inventoryNumber").value("SH-0019"));
        perform(get("/api/operations/repairs"), otherPoint)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + repairId + ")]").isEmpty());

        complete(repairId, otherPoint).andExpect(status().isForbidden());
        complete(repairId, technician)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unitStatus").value("READY"))
                .andExpect(jsonPath("$.workDone").value("Заменен ремень"));
        complete(repairId, technician).andExpect(status().isConflict());
        assertThat(unitStatus()).isEqualTo("READY");
    }

    private ResultActions send(String token) throws Exception {
        return perform(post("/api/operations/repairs"), token,
                Map.of("unitId", UNIT, "reason", "Шумит мотор при запуске"));
    }

    private ResultActions complete(long repairId, String token) throws Exception {
        return perform(post("/api/operations/repairs/" + repairId + "/complete"), token,
                Map.of("cost", 2300, "workDone", "Заменен ремень"));
    }

    private String unitStatus() {
        return jdbc.queryForObject("SELECT status FROM sharely_core.equipment_unit WHERE id = ?", String.class, UNIT);
    }
}
