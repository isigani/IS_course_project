package ru.itmo.sharely.core.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class TransferPlanRepository {

    private final JdbcClient jdbc;

    public List<Shortage> shortages(int horizonDays, Long modelId, Long pointId) {
        return jdbc.sql("""
                        SELECT * FROM (
                            SELECT n.model_id, m.name AS model_name, n.point_id, p.name AS point_name, n.min_stock,
                                   (SELECT COUNT(*) FROM sharely_core.free_units(n.model_id, n.point_id,
                                           CURRENT_DATE, CURRENT_DATE + :horizon - 1))::INT AS free
                            FROM sharely_core.stock_norm n
                            JOIN sharely_core.equipment_model m ON m.id = n.model_id
                            JOIN sharely_core.pickup_point p ON p.id = n.point_id
                            WHERE p.active AND n.min_stock > 0
                              AND n.model_id = COALESCE(CAST(:model AS BIGINT), n.model_id)
                              AND n.point_id = COALESCE(CAST(:point AS BIGINT), n.point_id)
                              AND NOT EXISTS (SELECT 1 FROM sharely_core.transfer t
                                              JOIN sharely_core.equipment_unit u ON u.id = t.unit_id
                                              WHERE u.model_id = n.model_id AND t.to_point_id = n.point_id
                                                AND t.status IN ('CREATED', 'SENT'))
                        ) s
                        WHERE s.free < s.min_stock
                        ORDER BY s.model_id, s.point_id""")
                .param("horizon", horizonDays)
                .param("model", modelId)
                .param("point", pointId)
                .query(Shortage.class)
                .list();
    }

    public Optional<Donor> donor(long modelId, long toPointId, int horizonDays, int minDays) {
        return jdbc.sql("""
                        WITH free AS (
                            SELECT p.id AS point_id, p.name AS point_name, f.id AS unit_id,
                                   f.inventory_number, f.status
                            FROM sharely_core.pickup_point p
                            CROSS JOIN LATERAL sharely_core.free_units(:model, p.id,
                                    CURRENT_DATE, CURRENT_DATE + :horizon - 1) f
                            WHERE p.active AND p.id <> :to
                        ), surplus AS (
                            SELECT f.point_id, COUNT(*) - COALESCE(MAX(n.min_stock), 0) AS surplus
                            FROM free f
                            LEFT JOIN sharely_core.stock_norm n ON n.model_id = :model AND n.point_id = f.point_id
                            GROUP BY f.point_id
                        )
                        SELECT f.unit_id, f.inventory_number, f.point_id, f.point_name, s.surplus::INT AS surplus
                        FROM free f
                        JOIN surplus s ON s.point_id = f.point_id
                        WHERE s.surplus > 0 AND f.status = 'READY'
                          AND NOT EXISTS (SELECT 1 FROM sharely_core.rental r
                                          WHERE r.unit_id = f.unit_id AND r.end_date >= CURRENT_DATE
                                            AND r.status NOT IN ('CANCELLED', 'NO_SHOW', 'CLOSED'))
                          AND NOT EXISTS (SELECT 1 FROM sharely_core.transfer t
                                          WHERE t.unit_id = f.unit_id AND t.status <> 'CANCELLED'
                                            AND COALESCE(t.received_at, t.created_at)
                                                > NOW() - MAKE_INTERVAL(days => :minDays))
                        ORDER BY s.surplus DESC, f.point_id, f.unit_id
                        LIMIT 1""")
                .param("model", modelId)
                .param("to", toPointId)
                .param("horizon", horizonDays)
                .param("minDays", minDays)
                .query(Donor.class)
                .optional();
    }

    public boolean shortageReportedToday(long modelId, long pointId) {
        return jdbc.sql("""
                        SELECT EXISTS (SELECT 1 FROM sharely_core.outbox_event e
                                       WHERE e.target = 'NOTIFY' AND e.event_type = 'STOCK_SHORTAGE'
                                         AND e.payload ->> 'model_id' = CAST(? AS TEXT)
                                         AND e.payload ->> 'point_id' = CAST(? AS TEXT)
                                         AND e.created_at >= CURRENT_DATE)""")
                .params(modelId, pointId)
                .query(Boolean.class)
                .single();
    }

    public List<Long> staleTransfers(int hours) {
        return jdbc.sql("""
                        SELECT t.id FROM sharely_core.transfer t
                        WHERE t.status = 'CREATED' AND t.created_at < NOW() - MAKE_INTERVAL(hours => ?)
                          AND NOT EXISTS (SELECT 1 FROM sharely_core.outbox_event e
                                          WHERE e.target = 'NOTIFY' AND e.event_type = 'TRANSFER_STALE'
                                            AND e.payload ->> 'transfer_id' = t.id::TEXT)
                        ORDER BY t.id""")
                .param(hours)
                .query(Long.class)
                .list();
    }

    public record Shortage(long modelId, String modelName, long pointId, String pointName, int minStock, int free) {
    }

    public record Donor(long unitId, String inventoryNumber, long pointId, String pointName, int surplus) {
    }
}
