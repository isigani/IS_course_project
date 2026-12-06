SET search_path TO sharely_core;

INSERT INTO setting (key, value, value_type, description) VALUES
    ('dispute.days', '14', 'INT', 'Сколько суток после техосмотра клиент может оспорить удержание из залога');

CREATE TABLE repair (
    id            BIGSERIAL PRIMARY KEY,
    unit_id       BIGINT        NOT NULL REFERENCES equipment_unit (id),
    inspection_id BIGINT        UNIQUE REFERENCES inspection (id),
    reason        VARCHAR(2000) NOT NULL CHECK (BTRIM(reason) <> ''),
    sent_by       BIGINT        NOT NULL REFERENCES app_user (id),
    sent_at       TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    returned_by   BIGINT        REFERENCES app_user (id),
    returned_at   TIMESTAMPTZ,
    cost          NUMERIC(12,2) CHECK (cost >= 0),
    work_done     VARCHAR(2000),
    CHECK ((returned_at IS NULL) = (returned_by IS NULL)),
    CHECK ((returned_at IS NULL) = (cost IS NULL)),
    CHECK ((returned_at IS NULL) = (work_done IS NULL)),
    CHECK (returned_at IS NULL OR returned_at >= sent_at)
);

CREATE UNIQUE INDEX repair_open_unit_uq ON repair (unit_id) WHERE returned_at IS NULL;
CREATE INDEX repair_returned_at_idx ON repair (returned_at);

CREATE TABLE deposit_dispute (
    id             BIGSERIAL PRIMARY KEY,
    rental_id      BIGINT        NOT NULL UNIQUE REFERENCES rental (id),
    reason         VARCHAR(2000) NOT NULL CHECK (BTRIM(reason) <> ''),
    claimed_amount NUMERIC(12,2) NOT NULL CHECK (claimed_amount > 0),
    status         VARCHAR(8)    NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN', 'ACCEPTED', 'REJECTED')),
    compensation   NUMERIC(12,2) CHECK (compensation > 0),
    debt_written_off NUMERIC(12,2) CHECK (debt_written_off >= 0),
    resolution     VARCHAR(2000),
    resolved_by    BIGINT        REFERENCES app_user (id),
    created_at     TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    resolved_at    TIMESTAMPTZ,
    CHECK ((status = 'OPEN') = (resolved_by IS NULL)),
    CHECK ((status = 'OPEN') = (resolved_at IS NULL)),
    CHECK (status = 'OPEN' OR BTRIM(resolution) <> ''),
    CHECK ((status = 'ACCEPTED') = (compensation IS NOT NULL)),
    CHECK ((status = 'ACCEPTED') = (debt_written_off IS NOT NULL)),
    CHECK (compensation IS NULL OR compensation <= claimed_amount),
    CHECK (debt_written_off IS NULL OR debt_written_off <= compensation)
);

CREATE INDEX deposit_dispute_open_idx ON deposit_dispute (created_at) WHERE status = 'OPEN';

CREATE FUNCTION sharely_core.rental_deduction(p_rental BIGINT) RETURNS NUMERIC AS $$
    SELECT r.penalty_amount + COALESCE((SELECT SUM(d.amount)
                                        FROM sharely_core.inspection AS i
                                        JOIN sharely_core.damage_item AS d ON d.inspection_id = i.id
                                        WHERE i.rental_id = r.id), 0)
    FROM sharely_core.rental AS r
    WHERE r.id = p_rental;
$$ LANGUAGE sql STABLE;

CREATE FUNCTION sharely_core.sync_repair() RETURNS trigger AS $$
DECLARE
    v_status VARCHAR;
BEGIN
    SELECT status INTO v_status FROM sharely_core.equipment_unit WHERE id = NEW.unit_id FOR UPDATE;
    IF TG_OP = 'INSERT' THEN
        IF v_status NOT IN ('READY', 'INSPECTION') THEN
            RAISE EXCEPTION 'Единицу % нельзя отправить в ремонт (статус %)', NEW.unit_id, v_status;
        END IF;
        UPDATE sharely_core.equipment_unit SET status = 'REPAIR' WHERE id = NEW.unit_id;
        RETURN NEW;
    END IF;
    IF NEW.unit_id <> OLD.unit_id OR NEW.sent_at <> OLD.sent_at THEN
        RAISE EXCEPTION 'Ремонт %: нельзя менять единицу и дату отправки', OLD.id;
    END IF;
    IF OLD.returned_at IS NOT NULL THEN
        RAISE EXCEPTION 'Ремонт % уже завершен', OLD.id;
    END IF;
    IF NEW.returned_at IS NOT NULL THEN
        UPDATE sharely_core.equipment_unit SET status = 'READY' WHERE id = NEW.unit_id;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER repair_sync_trg BEFORE INSERT OR UPDATE ON repair
    FOR EACH ROW EXECUTE FUNCTION sync_repair();
CREATE TRIGGER repair_sender_role_trg BEFORE INSERT OR UPDATE OF sent_by ON repair
    FOR EACH ROW EXECUTE FUNCTION check_user_role('sent_by', 'TECHNICIAN');
CREATE TRIGGER repair_returner_role_trg BEFORE INSERT OR UPDATE OF returned_by ON repair
    FOR EACH ROW EXECUTE FUNCTION check_user_role('returned_by', 'TECHNICIAN');

CREATE FUNCTION sharely_core.check_dispute() RETURNS trigger AS $$
DECLARE
    v_status    VARCHAR;
    v_finished  TIMESTAMPTZ;
    v_deduction NUMERIC;
BEGIN
    IF TG_OP = 'UPDATE' THEN
        IF NEW.rental_id <> OLD.rental_id OR NEW.claimed_amount <> OLD.claimed_amount THEN
            RAISE EXCEPTION 'Спор %: нельзя менять аренду и сумму требования', OLD.id;
        END IF;
        IF OLD.status <> 'OPEN' THEN
            RAISE EXCEPTION 'Спор % уже рассмотрен', OLD.id;
        END IF;
        RETURN NEW;
    END IF;
    SELECT r.status, i.finished_at INTO v_status, v_finished
    FROM sharely_core.rental AS r
    LEFT JOIN sharely_core.inspection AS i ON i.rental_id = r.id
    WHERE r.id = NEW.rental_id;
    IF v_status <> 'CLOSED' OR v_finished IS NULL THEN
        RAISE EXCEPTION 'Оспорить удержание можно только после техосмотра и закрытия аренды';
    END IF;
    IF NOW() > v_finished + MAKE_INTERVAL(days => sharely_core.get_setting_num('dispute.days')::INTEGER) THEN
        RAISE EXCEPTION 'Срок для спора по аренде % истек', NEW.rental_id;
    END IF;
    v_deduction := sharely_core.rental_deduction(NEW.rental_id);
    IF v_deduction = 0 THEN
        RAISE EXCEPTION 'По аренде % ничего не удержано', NEW.rental_id;
    END IF;
    IF NEW.claimed_amount > v_deduction THEN
        RAISE EXCEPTION 'Требование (%) больше удержания (%)', NEW.claimed_amount, v_deduction;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER deposit_dispute_check_trg BEFORE INSERT OR UPDATE ON deposit_dispute
    FOR EACH ROW EXECUTE FUNCTION check_dispute();
CREATE TRIGGER deposit_dispute_role_trg BEFORE INSERT OR UPDATE OF resolved_by ON deposit_dispute
    FOR EACH ROW EXECUTE FUNCTION check_user_role('resolved_by', 'MANAGER', 'ADMIN');

CREATE FUNCTION sharely_core.report_utilization(p_from DATE, p_to DATE)
RETURNS TABLE (point_id BIGINT, point_name VARCHAR, model_id BIGINT, model_name VARCHAR, units BIGINT,
               rented_days BIGINT, utilization NUMERIC) AS $$
    WITH fleet AS (
        SELECT u.point_id, u.model_id, COUNT(*) AS units
        FROM sharely_core.equipment_unit AS u
        WHERE u.status NOT IN ('WRITTEN_OFF', 'SOLD')
        GROUP BY u.point_id, u.model_id
    ), busy AS (
        SELECT r.point_id, u.model_id,
               SUM(LEAST(COALESCE(r.actual_return_at::DATE, GREATEST(r.end_date, CURRENT_DATE)), p_to)
                   - GREATEST(r.start_date, p_from) + 1) AS days
        FROM sharely_core.rental AS r
        JOIN sharely_core.equipment_unit AS u ON u.id = r.unit_id
        WHERE r.status IN ('ACTIVE', 'OVERDUE', 'INSPECTION', 'CLOSED')
          AND r.start_date <= p_to
          AND COALESCE(r.actual_return_at::DATE, GREATEST(r.end_date, CURRENT_DATE)) >= p_from
        GROUP BY r.point_id, u.model_id
    )
    SELECT p.id, p.name, m.id, m.name, f.units, COALESCE(b.days, 0)::BIGINT,
           ROUND(100.0 * COALESCE(b.days, 0) / (f.units * (p_to - p_from + 1)), 1)
    FROM fleet AS f
    JOIN sharely_core.pickup_point AS p ON p.id = f.point_id
    JOIN sharely_core.equipment_model AS m ON m.id = f.model_id
    LEFT JOIN busy AS b ON b.point_id = f.point_id AND b.model_id = f.model_id
    ORDER BY p.id, m.id;
$$ LANGUAGE sql STABLE;

CREATE FUNCTION sharely_core.report_revenue(p_from DATE, p_to DATE)
RETURNS TABLE (category_id BIGINT, category_name VARCHAR, payments BIGINT, received NUMERIC, refunded NUMERIC,
               net NUMERIC) AS $$
    SELECT c.id, c.name, COUNT(*),
           COALESCE(SUM(p.amount) FILTER (WHERE p.type <> 'REFUND'), 0),
           COALESCE(SUM(p.amount) FILTER (WHERE p.type = 'REFUND'), 0),
           COALESCE(SUM(CASE WHEN p.type = 'REFUND' THEN -p.amount ELSE p.amount END), 0)
    FROM sharely_payment.payment AS p
    JOIN sharely_core.rental AS r ON r.id = p.rental_id
    JOIN sharely_core.equipment_unit AS u ON u.id = r.unit_id
    JOIN sharely_core.equipment_model AS m ON m.id = u.model_id
    JOIN sharely_core.category AS c ON c.id = m.category_id
    WHERE p.status = 'SUCCEEDED'
      AND p.created_at >= p_from AND p.created_at < p_to + 1
    GROUP BY c.id, c.name
    ORDER BY c.id;
$$ LANGUAGE sql STABLE;

CREATE FUNCTION sharely_core.report_overdue()
RETURNS TABLE (rental_id BIGINT, client_name VARCHAR, client_phone VARCHAR, model_name VARCHAR,
               inventory_number VARCHAR, point_name VARCHAR, end_date DATE, overdue_days INTEGER,
               expected_penalty NUMERIC) AS $$
    SELECT r.id, a.full_name, a.phone, m.name, u.inventory_number, p.name, r.end_date,
           CURRENT_DATE - r.end_date,
           ROUND(m.daily_rate * sharely_core.get_setting_num('penalty.overdue_coef') * (CURRENT_DATE - r.end_date), 2)
    FROM sharely_core.rental AS r
    JOIN sharely_core.client_profile AS cp ON cp.id = r.client_id
    JOIN sharely_core.app_user AS a ON a.id = cp.user_id
    JOIN sharely_core.equipment_unit AS u ON u.id = r.unit_id
    JOIN sharely_core.equipment_model AS m ON m.id = u.model_id
    JOIN sharely_core.pickup_point AS p ON p.id = r.point_id
    WHERE r.status = 'OVERDUE'
    ORDER BY r.end_date, r.id;
$$ LANGUAGE sql STABLE;

CREATE FUNCTION sharely_core.report_damages(p_from DATE, p_to DATE)
RETURNS TABLE (model_id BIGINT, model_name VARCHAR, inspections BIGINT, damaged BIGINT, damage_amount NUMERIC,
               repairs BIGINT, repair_cost NUMERIC) AS $$
    WITH checked AS (
        SELECT u.model_id, COUNT(*) AS inspections,
               COUNT(*) FILTER (WHERE i.result <> 'OK') AS damaged,
               COALESCE(SUM((SELECT SUM(d.amount) FROM sharely_core.damage_item AS d
                             WHERE d.inspection_id = i.id)), 0) AS damage_amount
        FROM sharely_core.inspection AS i
        JOIN sharely_core.rental AS r ON r.id = i.rental_id
        JOIN sharely_core.equipment_unit AS u ON u.id = r.unit_id
        WHERE i.finished_at >= p_from AND i.finished_at < p_to + 1
        GROUP BY u.model_id
    ), repaired AS (
        SELECT u.model_id, COUNT(*) AS repairs, COALESCE(SUM(rp.cost), 0) AS repair_cost
        FROM sharely_core.repair AS rp
        JOIN sharely_core.equipment_unit AS u ON u.id = rp.unit_id
        WHERE rp.sent_at >= p_from AND rp.sent_at < p_to + 1
        GROUP BY u.model_id
    )
    SELECT m.id, m.name, COALESCE(c.inspections, 0), COALESCE(c.damaged, 0), COALESCE(c.damage_amount, 0),
           COALESCE(rp.repairs, 0), COALESCE(rp.repair_cost, 0)
    FROM sharely_core.equipment_model AS m
    LEFT JOIN checked AS c ON c.model_id = m.id
    LEFT JOIN repaired AS rp ON rp.model_id = m.id
    WHERE c.model_id IS NOT NULL OR rp.model_id IS NOT NULL
    ORDER BY m.id;
$$ LANGUAGE sql STABLE;

RESET search_path;
