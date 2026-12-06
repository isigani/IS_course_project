package ru.itmo.sharely.core.service.fleet;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.itmo.sharely.core.IntegrationTest;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TransferFlowIntegrationTest extends IntegrationTest {

    private static final String EMPLOYEE_POINTS_1_2 = "ivanov@sharely.ru";
    private static final String EMPLOYEE_POINT_3 = "sidorov@sharely.ru";
    private static final String MANAGER = "manager@sharely.ru";
    private static final long SEED_TRANSFERS = 2;

    @Autowired
    private TransferPlanner planner;

    @BeforeEach
    @AfterEach
    void reset() {
        jdbc.update("DELETE FROM sharely_core.stock_norm WHERE (model_id, point_id) IN ((4, 3), (12, 1))");
        jdbc.update("UPDATE sharely_core.transfer SET status = 'CANCELLED' WHERE id > ? AND status = 'CREATED'",
                SEED_TRANSFERS);
        jdbc.update("DELETE FROM sharely_core.transfer WHERE id > ?", SEED_TRANSFERS);
        jdbc.update("""
                UPDATE sharely_core.equipment_unit SET status = 'READY', point_id = CASE id WHEN 10 THEN 2 ELSE 1 END
                WHERE id IN (10, 23)""");
        jdbc.update("""
                DELETE FROM sharely_core.outbox_event
                WHERE event_type IN ('STOCK_SHORTAGE', 'TRANSFER_STALE', 'TRANSFER_CREATED', 'TRANSFER_SENT',
                                     'TRANSFER_CANCELLED')""");
    }

    @Test
    void shortageCreatesTransferFromSurplusPointThatStaffSendAndReceive() throws Exception {
        jdbc.update("INSERT INTO sharely_core.stock_norm (model_id, point_id, min_stock) VALUES (4, 3, 1)");

        assertThat(planner.planFor(4, 3)).isEqualTo(1);
        assertThat(planner.planFor(4, 3)).isZero();
        Map<String, Object> transfer = jdbc.queryForMap("""
                SELECT id, unit_id, from_point_id, reason, created_by FROM sharely_core.transfer
                WHERE id > ? ORDER BY id""", SEED_TRANSFERS);
        long transferId = (Long) transfer.get("id");
        assertThat(transfer).containsEntry("unit_id", 10L).containsEntry("from_point_id", 2L)
                .containsEntry("reason", "AUTO").containsEntry("created_by", null);
        assertThat(unit(10)).isEqualTo("TRANSFER_RESERVED/2");
        assertThat(notified("TRANSFER_CREATED", "transfer_id", transferId)).containsExactly(3L, 4L, 5L);

        String sender = login(EMPLOYEE_POINTS_1_2, SEED_PASSWORD);
        String receiver = login(EMPLOYEE_POINT_3, SEED_PASSWORD);
        perform(get("/api/operations/transfers"), sender)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + transferId + ")].status").value("CREATED"));
        perform(post(action(transferId, "send")), receiver).andExpect(status().isForbidden());
        perform(post(action(transferId, "receive")), receiver).andExpect(status().isConflict());
        perform(post(action(transferId, "send")), sender)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SENT"))
                .andExpect(jsonPath("$.sentById").value(3));
        assertThat(unit(10)).isEqualTo("IN_TRANSIT/2");
        assertThat(notified("TRANSFER_SENT", "transfer_id", transferId)).containsExactly(5L);

        perform(post(action(transferId, "receive")), sender).andExpect(status().isForbidden());
        perform(post(action(transferId, "receive")), receiver)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RECEIVED"))
                .andExpect(jsonPath("$.receivedById").value(5));
        assertThat(unit(10)).isEqualTo("READY/3");
        assertThat(planner.planFor(4, 3)).isZero();
    }

    @Test
    void shortageWithoutSurplusNotifiesManagerOncePerDay() {
        jdbc.update("INSERT INTO sharely_core.stock_norm (model_id, point_id, min_stock) VALUES (12, 1, 2)");

        assertThat(planner.planFor(12, 1)).isZero();
        assertThat(planner.planFor(12, 1)).isZero();
        assertThat(notified("STOCK_SHORTAGE", "model_id", 12)).containsExactly(2L);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM sharely_core.transfer WHERE id > ?", Long.class,
                SEED_TRANSFERS)).isZero();
    }

    @Test
    void staleTransferIsReportedToManagerWhoCancelsIt() throws Exception {
        long transferId = jdbc.queryForObject("""
                INSERT INTO sharely_core.transfer (unit_id, from_point_id, to_point_id, reason, created_at)
                VALUES (23, 1, 3, 'AUTO', NOW() - INTERVAL '25 hours') RETURNING id""", Long.class);

        assertThat(planner.remindStale()).isEqualTo(1);
        assertThat(planner.remindStale()).isZero();
        assertThat(notified("TRANSFER_STALE", "transfer_id", transferId)).containsExactly(2L);

        perform(post(action(transferId, "cancel")), login(EMPLOYEE_POINTS_1_2, SEED_PASSWORD))
                .andExpect(status().isForbidden());
        String manager = login(MANAGER, SEED_PASSWORD);
        perform(post(action(transferId, "cancel")), manager)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
        perform(post(action(transferId, "cancel")), manager).andExpect(status().isConflict());
        assertThat(unit(23)).isEqualTo("READY/1");
    }

    @Test
    void managerCreatesManualTransferAndGenericCrudIsReadOnly() throws Exception {
        String manager = login(MANAGER, SEED_PASSWORD);
        String employee = login(EMPLOYEE_POINTS_1_2, SEED_PASSWORD);
        Map<String, Object> request = Map.of("unitId", 23, "toPointId", 3);

        perform(post("/api/operations/transfers"), employee, request).andExpect(status().isForbidden());
        long transferId = body(perform(post("/api/operations/transfers"), manager, request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reason").value("MANUAL"))
                .andExpect(jsonPath("$.fromPointId").value(1))
                .andExpect(jsonPath("$.createdById").value(2))).get("id").asLong();
        perform(post("/api/operations/transfers"), manager, request).andExpect(status().isConflict());
        assertThat(unit(23)).isEqualTo("TRANSFER_RESERVED/1");
        assertThat(notified("TRANSFER_CREATED", "transfer_id", transferId)).containsExactly(3L, 5L);

        perform(get("/api/transfers/" + transferId), employee)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CREATED"));
        perform(put("/api/transfers/" + transferId), manager, Map.of("status", "RECEIVED"))
                .andExpect(status().isForbidden());
        perform(put("/api/rentals/1"), employee, Map.of("status", "CLOSED")).andExpect(status().isForbidden());
    }

    private static String action(long transferId, String action) {
        return "/api/operations/transfers/" + transferId + "/" + action;
    }

    private String unit(long unitId) {
        return jdbc.queryForObject("SELECT status || '/' || point_id FROM sharely_core.equipment_unit WHERE id = ?",
                String.class, unitId);
    }

    private List<Long> notified(String type, String key, long value) {
        return jdbc.queryForList("""
                SELECT DISTINCT (payload ->> 'user_id')::BIGINT AS user_id FROM sharely_core.outbox_event
                WHERE target = 'NOTIFY' AND event_type = ? AND payload ->> ? = ?
                ORDER BY user_id""", Long.class, type, key, String.valueOf(value));
    }
}
