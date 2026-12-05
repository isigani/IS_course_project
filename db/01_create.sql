CREATE SCHEMA sharely_core;
CREATE SCHEMA sharely_payment;
CREATE SCHEMA sharely_rating;
CREATE SCHEMA sharely_notify;

SET search_path TO sharely_core;

CREATE TABLE app_user (
    id             BIGSERIAL PRIMARY KEY,
    full_name      VARCHAR(150) NOT NULL CHECK (BTRIM(full_name) <> ''),
    email          VARCHAR(254) NOT NULL UNIQUE CHECK (email ~ '^[^@\s]+@[^@\s]+\.[^@\s]+$'),
    phone          VARCHAR(16)  NOT NULL UNIQUE CHECK (phone ~ '^\+[0-9]{10,15}$'),
    password_hash  CHAR(60)     NOT NULL,
    role           VARCHAR(10)  NOT NULL
                   CHECK (role IN ('CLIENT', 'EMPLOYEE', 'TECHNICIAN', 'MANAGER', 'ADMIN')),
    email_verified BOOLEAN      NOT NULL DEFAULT FALSE,
    blocked        BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE trust_level (
    id                 SMALLINT PRIMARY KEY,
    code               VARCHAR(10)  NOT NULL UNIQUE,
    name               VARCHAR(30)  NOT NULL UNIQUE,
    min_rating         SMALLINT     NOT NULL CHECK (min_rating BETWEEN 0 AND 100),
    max_rating         SMALLINT     NOT NULL CHECK (max_rating BETWEEN 0 AND 100),
    deposit_coef       NUMERIC(3,2) NOT NULL CHECK (deposit_coef > 0),
    max_days           SMALLINT     NOT NULL CHECK (max_days >= 0),
    max_active_rentals SMALLINT     NOT NULL CHECK (max_active_rentals >= 0),
    max_cost_class     CHAR(1)      CHECK (max_cost_class IN ('A', 'B', 'C')),
    discount_percent   SMALLINT     NOT NULL DEFAULT 0 CHECK (discount_percent BETWEEN 0 AND 25),
    CHECK (min_rating <= max_rating),

    CONSTRAINT trust_level_range_excl
        EXCLUDE USING gist (INT4RANGE(min_rating, max_rating, '[]') WITH &&)
);

CREATE TABLE client_profile (
    id                    BIGSERIAL PRIMARY KEY,
    user_id               BIGINT        NOT NULL UNIQUE REFERENCES app_user (id),
    birth_date            DATE          NOT NULL,
    passport_encrypted    BYTEA,
    passport_hash         CHAR(64)      UNIQUE,
    verification          VARCHAR(8)    NOT NULL DEFAULT 'NONE'
                          CHECK (verification IN ('NONE', 'PENDING', 'VERIFIED')),
    verified_by           BIGINT        REFERENCES app_user (id),
    verified_at           TIMESTAMPTZ,
    rating                SMALLINT      NOT NULL DEFAULT 50 CHECK (rating BETWEEN 0 AND 100),
    trust_level_id        SMALLINT      NOT NULL DEFAULT 3 REFERENCES trust_level (id),
    debt                  NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (debt >= 0),
    booking_blocked_until TIMESTAMPTZ,
    pd_consent_at         TIMESTAMPTZ   NOT NULL,

    CHECK ((passport_encrypted IS NULL) = (passport_hash IS NULL)),

    CHECK (verification = 'NONE' OR passport_encrypted IS NOT NULL),

    CHECK ((verification = 'VERIFIED') = (verified_by IS NOT NULL AND verified_at IS NOT NULL))
);

CREATE TABLE setting (
    id          BIGSERIAL PRIMARY KEY,
    key         VARCHAR(64)  NOT NULL UNIQUE,
    value       VARCHAR(500) NOT NULL,
    value_type  VARCHAR(7)   NOT NULL CHECK (value_type IN ('INT', 'DECIMAL', 'BOOL', 'STRING')),
    description VARCHAR(300),
    updated_by  BIGINT       REFERENCES app_user (id),
    updated_at  TIMESTAMPTZ,
    CHECK (value_type <> 'INT' OR value ~ '^-?[0-9]+$'),
    CHECK (value_type <> 'DECIMAL' OR value ~ '^-?[0-9]+(\.[0-9]+)?$'),
    CHECK (value_type <> 'BOOL' OR value IN ('true', 'false'))
);

CREATE TABLE pickup_point (
    id         BIGSERIAL PRIMARY KEY,
    name       VARCHAR(100) NOT NULL UNIQUE,
    address    VARCHAR(300) NOT NULL,
    work_hours VARCHAR(100),
    active     BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE employee_point (
    user_id  BIGINT NOT NULL REFERENCES app_user (id),
    point_id BIGINT NOT NULL REFERENCES pickup_point (id),
    PRIMARY KEY (user_id, point_id)
);

CREATE TABLE category (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE CHECK (BTRIM(name) <> ''),
    description TEXT
);

CREATE TABLE equipment_model (
    id              BIGSERIAL PRIMARY KEY,
    category_id     BIGINT        NOT NULL REFERENCES category (id),
    name            VARCHAR(150)  NOT NULL UNIQUE CHECK (BTRIM(name) <> ''),
    description     TEXT,
    specs           JSONB,
    instruction_url VARCHAR(500),
    daily_rate      NUMERIC(10,2) NOT NULL CHECK (daily_rate > 0),
    base_deposit    NUMERIC(12,2) NOT NULL CHECK (base_deposit > 0),
    cost_class      CHAR(1)       NOT NULL CHECK (cost_class IN ('A', 'B', 'C')),
    buyout_allowed  BOOLEAN       NOT NULL DEFAULT FALSE,
    published       BOOLEAN       NOT NULL DEFAULT FALSE
);

CREATE TABLE model_photo (
    id         BIGSERIAL PRIMARY KEY,
    model_id   BIGINT       NOT NULL REFERENCES equipment_model (id) ON DELETE CASCADE,
    url        VARCHAR(500) NOT NULL,
    sort_order SMALLINT     NOT NULL CHECK (sort_order >= 0),
    UNIQUE (model_id, sort_order)
);

CREATE TABLE checklist_item (
    id         BIGSERIAL PRIMARY KEY,
    model_id   BIGINT       NOT NULL REFERENCES equipment_model (id) ON DELETE CASCADE,
    text       VARCHAR(300) NOT NULL CHECK (BTRIM(text) <> ''),
    sort_order SMALLINT     NOT NULL CHECK (sort_order >= 0),
    UNIQUE (model_id, sort_order)
);

CREATE TABLE stock_norm (
    model_id  BIGINT  NOT NULL REFERENCES equipment_model (id),
    point_id  BIGINT  NOT NULL REFERENCES pickup_point (id),
    min_stock INTEGER NOT NULL CHECK (min_stock >= 0),
    PRIMARY KEY (model_id, point_id)
);

CREATE TABLE equipment_unit (
    id               BIGSERIAL PRIMARY KEY,
    model_id         BIGINT        NOT NULL REFERENCES equipment_model (id),
    inventory_number VARCHAR(30)   NOT NULL UNIQUE,
    point_id         BIGINT        NOT NULL REFERENCES pickup_point (id),
    status           VARCHAR(17)   NOT NULL DEFAULT 'READY'
                     CHECK (status IN ('READY', 'RENTED', 'INSPECTION', 'REPAIR', 'TRANSFER_RESERVED',
                                       'IN_TRANSIT', 'WRITTEN_OFF', 'SOLD')),
    buyout_price     NUMERIC(12,2) CHECK (buyout_price > 0),
    created_at       TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE TABLE transfer (
    id            BIGSERIAL PRIMARY KEY,
    unit_id       BIGINT      NOT NULL REFERENCES equipment_unit (id),
    from_point_id BIGINT      NOT NULL REFERENCES pickup_point (id),
    to_point_id   BIGINT      NOT NULL REFERENCES pickup_point (id),
    status        VARCHAR(9)  NOT NULL DEFAULT 'CREATED'
                  CHECK (status IN ('CREATED', 'SENT', 'RECEIVED', 'CANCELLED')),
    reason        VARCHAR(6)  NOT NULL CHECK (reason IN ('AUTO', 'MANUAL')),
    created_by    BIGINT      REFERENCES app_user (id),
    sent_by       BIGINT      REFERENCES app_user (id),
    received_by   BIGINT      REFERENCES app_user (id),
    created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    sent_at       TIMESTAMPTZ,
    received_at   TIMESTAMPTZ,
    CHECK (from_point_id <> to_point_id),

    CHECK ((reason = 'MANUAL') = (created_by IS NOT NULL)),
    CHECK (status NOT IN ('SENT', 'RECEIVED') OR (sent_by IS NOT NULL AND sent_at IS NOT NULL)),
    CHECK (status <> 'RECEIVED' OR (received_by IS NOT NULL AND received_at IS NOT NULL))
);

CREATE TABLE rental (
    id               BIGSERIAL PRIMARY KEY,
    client_id        BIGINT        NOT NULL REFERENCES client_profile (id),
    unit_id          BIGINT        NOT NULL REFERENCES equipment_unit (id),
    point_id         BIGINT        NOT NULL REFERENCES pickup_point (id),
    start_date       DATE          NOT NULL,
    end_date         DATE          NOT NULL,
    delivery_type    VARCHAR(7)    NOT NULL CHECK (delivery_type IN ('PICKUP', 'COURIER')),
    delivery_address VARCHAR(300),
    rent_amount      NUMERIC(12,2) NOT NULL CHECK (rent_amount > 0),
    discount_percent SMALLINT      NOT NULL DEFAULT 0 CHECK (discount_percent BETWEEN 0 AND 25),
    deposit_amount   NUMERIC(12,2) NOT NULL CHECK (deposit_amount > 0),
    penalty_amount   NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (penalty_amount >= 0),
    status           VARCHAR(16)   NOT NULL DEFAULT 'AWAITING_PAYMENT'
                     CHECK (status IN ('AWAITING_PAYMENT', 'CONFIRMED', 'ACTIVE', 'OVERDUE',
                                       'INSPECTION', 'CLOSED', 'CANCELLED', 'NO_SHOW')),
    pickup_code      CHAR(6)       NOT NULL CHECK (pickup_code ~ '^[0-9]{6}$'),
    created_at       TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    expires_at       TIMESTAMPTZ,
    actual_return_at TIMESTAMPTZ,
    CONSTRAINT rental_dates_chk CHECK (end_date >= start_date),

    CONSTRAINT rental_courier_address_chk CHECK ((delivery_type = 'COURIER') = (delivery_address IS NOT NULL)),

    CONSTRAINT rental_unpaid_expires_chk CHECK (status <> 'AWAITING_PAYMENT' OR expires_at IS NOT NULL),

    CONSTRAINT rental_return_chk CHECK (actual_return_at IS NULL OR status IN ('INSPECTION', 'CLOSED'))
);

CREATE TABLE handover_act (
    id                  BIGSERIAL PRIMARY KEY,
    rental_id           BIGINT      NOT NULL REFERENCES rental (id),
    act_type            VARCHAR(6)  NOT NULL CHECK (act_type IN ('ISSUE', 'RETURN')),
    employee_id         BIGINT      NOT NULL REFERENCES app_user (id),
    point_id            BIGINT      NOT NULL REFERENCES pickup_point (id),
    completeness        TEXT        NOT NULL,
    comment             TEXT,
    client_confirmed_at TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (rental_id, act_type),

    CHECK (act_type = 'RETURN' OR client_confirmed_at IS NOT NULL)
);

CREATE TABLE act_photo (
    id       BIGSERIAL PRIMARY KEY,
    act_id   BIGINT       NOT NULL REFERENCES handover_act (id) ON DELETE CASCADE,
    url      VARCHAR(500) NOT NULL,
    taken_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE inspection (
    id            BIGSERIAL PRIMARY KEY,
    rental_id     BIGINT      NOT NULL UNIQUE REFERENCES rental (id),
    technician_id BIGINT      NOT NULL REFERENCES app_user (id),
    result        VARCHAR(7)  CHECK (result IN ('OK', 'DAMAGED', 'REPAIR')),
    sanitized     BOOLEAN     NOT NULL DEFAULT FALSE,
    comment       TEXT,
    started_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    finished_at   TIMESTAMPTZ,

    CHECK (finished_at IS NULL OR (finished_at >= started_at AND result IS NOT NULL AND sanitized))
);

CREATE TABLE damage_price (
    id       BIGSERIAL PRIMARY KEY,
    name     VARCHAR(150)  NOT NULL UNIQUE,
    severity VARCHAR(5)    NOT NULL CHECK (severity IN ('DIRT', 'MINOR', 'MAJOR')),
    amount   NUMERIC(12,2) NOT NULL CHECK (amount > 0),
    active   BOOLEAN       NOT NULL DEFAULT TRUE
);

CREATE TABLE damage_item (
    inspection_id   BIGINT        NOT NULL REFERENCES inspection (id),
    damage_price_id BIGINT        NOT NULL REFERENCES damage_price (id),
    quantity        SMALLINT      NOT NULL DEFAULT 1 CHECK (quantity > 0),
    amount          NUMERIC(12,2) NOT NULL CHECK (amount >= 0),
    photo_url       VARCHAR(500)  NOT NULL,
    comment         TEXT,
    PRIMARY KEY (inspection_id, damage_price_id)
);

CREATE TABLE buyout (
    id             BIGSERIAL PRIMARY KEY,
    rental_id      BIGINT        NOT NULL UNIQUE REFERENCES rental (id),
    price          NUMERIC(12,2) NOT NULL CHECK (price > 0),
    rent_credit    NUMERIC(12,2) NOT NULL CHECK (rent_credit >= 0),
    deposit_credit NUMERIC(12,2) NOT NULL CHECK (deposit_credit >= 0),
    status         VARCHAR(9)    NOT NULL DEFAULT 'PENDING'
                   CHECK (status IN ('PENDING', 'PAID', 'CANCELLED')),
    created_at     TIMESTAMPTZ   NOT NULL DEFAULT NOW(),

    CONSTRAINT buyout_rent_credit_chk CHECK (rent_credit <= price * 0.30)
);

CREATE TABLE outbox_event (
    id              BIGSERIAL PRIMARY KEY,
    target          VARCHAR(7)  NOT NULL CHECK (target IN ('PAYMENT', 'RATING', 'NOTIFY')),
    event_type      VARCHAR(50) NOT NULL,
    payload         JSONB       NOT NULL,
    status          VARCHAR(6)  NOT NULL DEFAULT 'NEW' CHECK (status IN ('NEW', 'SENT', 'FAILED')),
    attempts        INTEGER     NOT NULL DEFAULT 0 CHECK (attempts >= 0),
    next_attempt_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    sent_at         TIMESTAMPTZ,
    CHECK (status <> 'SENT' OR sent_at IS NOT NULL)
);

CREATE TABLE sharely_payment.payment (
    id                BIGSERIAL PRIMARY KEY,
    rental_id         BIGINT        NOT NULL REFERENCES sharely_core.rental (id),
    type              VARCHAR(9)    NOT NULL CHECK (type IN ('RENT', 'EXTENSION', 'BUYOUT', 'REFUND')),
    amount            NUMERIC(12,2) NOT NULL CHECK (amount > 0),
    status            VARCHAR(9)    NOT NULL DEFAULT 'PENDING'
                      CHECK (status IN ('PENDING', 'SUCCEEDED', 'FAILED')),
    refund_of_id      BIGINT        REFERENCES sharely_payment.payment (id),
    stripe_payment_id VARCHAR(255)  UNIQUE,
    idempotency_key   VARCHAR(64)   NOT NULL UNIQUE,
    card_last4        CHAR(4)       CHECK (card_last4 ~ '^[0-9]{4}$'),
    created_at        TIMESTAMPTZ   NOT NULL DEFAULT NOW(),

    CHECK ((type = 'REFUND') = (refund_of_id IS NOT NULL))
);

CREATE TABLE sharely_rating.rating_event (
    id           BIGSERIAL PRIMARY KEY,
    client_id    BIGINT      NOT NULL REFERENCES sharely_core.client_profile (id),
    rental_id    BIGINT      REFERENCES sharely_core.rental (id),
    event_type   VARCHAR(14) NOT NULL
                 CHECK (event_type IN ('ON_TIME', 'LATE_CANCEL', 'NO_SHOW', 'OVERDUE', 'DIRT',
                                       'MINOR_DAMAGE', 'MAJOR_DAMAGE', 'NOT_RETURNED', 'BUYOUT', 'MANUAL')),
    delta        SMALLINT    NOT NULL CHECK (delta BETWEEN -100 AND 100),
    rating_after SMALLINT    NOT NULL CHECK (rating_after BETWEEN 0 AND 100),
    comment      VARCHAR(500),
    created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CHECK (event_type <> 'MANUAL' OR comment IS NOT NULL),
    CHECK (event_type = 'MANUAL' OR rental_id IS NOT NULL)
);

CREATE TABLE sharely_rating.review (
    id         BIGSERIAL PRIMARY KEY,
    rental_id  BIGINT      NOT NULL REFERENCES sharely_core.rental (id),
    score      SMALLINT    NOT NULL CHECK (score BETWEEN 1 AND 5),
    text       VARCHAR(2000),
    hidden     BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE sharely_notify.notification (
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT       NOT NULL REFERENCES sharely_core.app_user (id),
    channel    VARCHAR(7)   NOT NULL CHECK (channel IN ('EMAIL', 'CABINET')),
    type       VARCHAR(40)  NOT NULL,
    title      VARCHAR(200) NOT NULL,
    body       TEXT         NOT NULL,
    status     VARCHAR(6)   NOT NULL DEFAULT 'NEW' CHECK (status IN ('NEW', 'SENT', 'READ', 'FAILED')),
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    read_at    TIMESTAMPTZ,
    CHECK ((status = 'READ') = (read_at IS NOT NULL))
);

CREATE UNIQUE INDEX rental_one_unpaid_uq ON sharely_core.rental (client_id)
    WHERE status = 'AWAITING_PAYMENT';

CREATE UNIQUE INDEX transfer_active_unit_uq ON sharely_core.transfer (unit_id)
    WHERE status IN ('CREATED', 'SENT');

CREATE UNIQUE INDEX review_visible_uq ON sharely_rating.review (rental_id)
    WHERE NOT hidden;

CREATE FUNCTION sharely_core.get_setting_num(p_key VARCHAR) RETURNS NUMERIC AS $$
    SELECT value::NUMERIC FROM sharely_core.setting WHERE key = p_key;
$$ LANGUAGE sql STABLE;

CREATE FUNCTION sharely_core.free_units(p_model BIGINT, p_point BIGINT, p_start DATE, p_end DATE)
RETURNS SETOF sharely_core.equipment_unit AS $$
    SELECT u.*
    FROM sharely_core.equipment_unit AS u
    WHERE u.model_id = p_model
      AND u.point_id = p_point
      AND u.status IN ('READY', 'RENTED', 'INSPECTION')
      AND NOT EXISTS (
          SELECT 1 FROM sharely_core.rental AS r
          WHERE r.unit_id = u.id
            AND r.status NOT IN ('CANCELLED', 'NO_SHOW')
            AND r.start_date <= p_end + 1 AND r.end_date + 1 >= p_start)
    ORDER BY u.id;
$$ LANGUAGE sql STABLE;

CREATE FUNCTION sharely_core.search_models(p_start DATE, p_end DATE, p_category BIGINT DEFAULT NULL,
                                           p_point BIGINT DEFAULT NULL, p_max_rate NUMERIC DEFAULT NULL,
                                           p_text VARCHAR DEFAULT NULL)
RETURNS TABLE (model_id BIGINT, name VARCHAR, daily_rate NUMERIC, cost_class CHAR,
               free_count BIGINT, avg_score NUMERIC) AS $$
    SELECT m.id, m.name, m.daily_rate, m.cost_class,
           (SELECT COUNT(*) FROM sharely_core.equipment_unit AS u
            WHERE u.model_id = m.id
              AND (p_point IS NULL OR u.point_id = p_point)
              AND u.status IN ('READY', 'RENTED', 'INSPECTION')
              AND NOT EXISTS (
                  SELECT 1 FROM sharely_core.rental AS r
                  WHERE r.unit_id = u.id AND r.status NOT IN ('CANCELLED', 'NO_SHOW')
                    AND r.start_date <= p_end + 1 AND r.end_date + 1 >= p_start)),
           (SELECT ROUND(AVG(rv.score), 1)
            FROM sharely_rating.review AS rv
            JOIN sharely_core.rental AS r ON r.id = rv.rental_id
            JOIN sharely_core.equipment_unit AS u ON u.id = r.unit_id
            WHERE u.model_id = m.id AND NOT rv.hidden)
    FROM sharely_core.equipment_model AS m
    WHERE m.published
      AND (p_category IS NULL OR m.category_id = p_category)
      AND (p_max_rate IS NULL OR m.daily_rate <= p_max_rate)
      AND (p_text IS NULL OR LOWER(m.name) LIKE LOWER(p_text) || '%')
    ORDER BY m.daily_rate;
$$ LANGUAGE sql STABLE;

CREATE PROCEDURE sharely_core.expire_unpaid_bookings() AS $$
DECLARE
    r RECORD;
BEGIN
    FOR r IN SELECT id, client_id FROM sharely_core.rental
             WHERE status = 'AWAITING_PAYMENT' AND expires_at < NOW()
             FOR UPDATE SKIP LOCKED
    LOOP
        UPDATE sharely_core.rental SET status = 'CANCELLED' WHERE id = r.id;
        UPDATE sharely_core.client_profile
        SET booking_blocked_until = NOW() + MAKE_INTERVAL(mins =>
            sharely_core.get_setting_num('booking.pause_minutes')::INTEGER)
        WHERE id = r.client_id;
    END LOOP;
END;
$$ LANGUAGE plpgsql;

CREATE FUNCTION sharely_core.check_user_role() RETURNS trigger AS $$
DECLARE
    v_user_id BIGINT;
    v_role    VARCHAR;
BEGIN
    v_user_id := (TO_JSONB(NEW) ->> TG_ARGV[0])::BIGINT;
    IF v_user_id IS NULL THEN
        RETURN NEW;
    END IF;
    SELECT role INTO v_role FROM sharely_core.app_user WHERE id = v_user_id;
    IF NOT v_role = ANY (TG_ARGV[1:]) THEN
        RAISE EXCEPTION '%.%: пользователь % имеет роль %, а нужна одна из %',
            TG_TABLE_NAME, TG_ARGV[0], v_user_id, v_role, TG_ARGV[1:];
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER client_profile_user_role_trg BEFORE INSERT OR UPDATE OF user_id ON client_profile
    FOR EACH ROW EXECUTE FUNCTION check_user_role('user_id', 'CLIENT');
CREATE TRIGGER client_profile_verifier_role_trg BEFORE INSERT OR UPDATE OF verified_by ON client_profile
    FOR EACH ROW EXECUTE FUNCTION check_user_role('verified_by', 'EMPLOYEE', 'MANAGER', 'ADMIN');
CREATE TRIGGER employee_point_role_trg BEFORE INSERT OR UPDATE ON employee_point
    FOR EACH ROW EXECUTE FUNCTION check_user_role('user_id', 'EMPLOYEE', 'TECHNICIAN');
CREATE TRIGGER handover_act_role_trg BEFORE INSERT OR UPDATE OF employee_id ON handover_act
    FOR EACH ROW EXECUTE FUNCTION check_user_role('employee_id', 'EMPLOYEE');
CREATE TRIGGER inspection_role_trg BEFORE INSERT OR UPDATE OF technician_id ON inspection
    FOR EACH ROW EXECUTE FUNCTION check_user_role('technician_id', 'TECHNICIAN');
CREATE TRIGGER transfer_creator_role_trg BEFORE INSERT OR UPDATE OF created_by ON transfer
    FOR EACH ROW EXECUTE FUNCTION check_user_role('created_by', 'MANAGER', 'ADMIN');
CREATE TRIGGER transfer_sender_role_trg BEFORE INSERT OR UPDATE OF sent_by ON transfer
    FOR EACH ROW EXECUTE FUNCTION check_user_role('sent_by', 'EMPLOYEE');
CREATE TRIGGER transfer_receiver_role_trg BEFORE INSERT OR UPDATE OF received_by ON transfer
    FOR EACH ROW EXECUTE FUNCTION check_user_role('received_by', 'EMPLOYEE');
CREATE TRIGGER setting_role_trg BEFORE INSERT OR UPDATE OF updated_by ON setting
    FOR EACH ROW EXECUTE FUNCTION check_user_role('updated_by', 'ADMIN');

CREATE FUNCTION sharely_core.check_client_age() RETURNS trigger AS $$
BEGIN
    IF NEW.birth_date > CURRENT_DATE - INTERVAL '18 years' THEN
        RAISE EXCEPTION 'Клиенту должно быть не меньше 18 лет';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER client_age_trg BEFORE INSERT OR UPDATE OF birth_date ON client_profile
    FOR EACH ROW EXECUTE FUNCTION check_client_age();

CREATE FUNCTION sharely_core.set_trust_level() RETURNS trigger AS $$
BEGIN
    SELECT id INTO NEW.trust_level_id
    FROM sharely_core.trust_level
    WHERE NEW.rating BETWEEN min_rating AND max_rating;
    IF NEW.trust_level_id IS NULL THEN
        RAISE EXCEPTION 'Нет уровня доверия для рейтинга %', NEW.rating;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER client_trust_level_trg BEFORE INSERT OR UPDATE OF rating, trust_level_id ON client_profile
    FOR EACH ROW EXECUTE FUNCTION set_trust_level();

CREATE FUNCTION sharely_core.check_rental_unit() RETURNS trigger AS $$
DECLARE
    v_unit sharely_core.equipment_unit%ROWTYPE;
BEGIN
    IF NEW.status IN ('CANCELLED', 'NO_SHOW') THEN
        RETURN NEW;
    END IF;
    SELECT * INTO v_unit FROM sharely_core.equipment_unit WHERE id = NEW.unit_id FOR UPDATE;
    IF TG_OP = 'INSERT' THEN
        IF v_unit.point_id <> NEW.point_id THEN
            RAISE EXCEPTION 'Единица % находится в другом пункте выдачи', NEW.unit_id;
        END IF;
        IF v_unit.status IN ('REPAIR', 'TRANSFER_RESERVED', 'IN_TRANSIT', 'WRITTEN_OFF', 'SOLD') THEN
            RAISE EXCEPTION 'Единицу % нельзя забронировать (статус %)', NEW.unit_id, v_unit.status;
        END IF;
    END IF;
    IF EXISTS (
        SELECT 1 FROM sharely_core.rental AS r
        WHERE r.unit_id = NEW.unit_id
          AND r.id <> NEW.id
          AND r.status NOT IN ('CANCELLED', 'NO_SHOW')

          AND r.start_date <= NEW.end_date + 1 AND r.end_date + 1 >= NEW.start_date
    ) THEN
        RAISE EXCEPTION 'Единица % уже забронирована на эти даты', NEW.unit_id;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER rental_unit_trg BEFORE INSERT OR UPDATE OF unit_id, start_date, end_date, status ON rental
    FOR EACH ROW EXECUTE FUNCTION check_rental_unit();

CREATE FUNCTION sharely_core.check_rental_status() RETURNS trigger AS $$
BEGIN
    IF NEW.status = OLD.status THEN
        RETURN NEW;
    END IF;
    IF NOT (OLD.status, NEW.status) IN (
        ('AWAITING_PAYMENT', 'CONFIRMED'), ('AWAITING_PAYMENT', 'CANCELLED'),
        ('CONFIRMED', 'ACTIVE'), ('CONFIRMED', 'CANCELLED'), ('CONFIRMED', 'NO_SHOW'),
        ('ACTIVE', 'OVERDUE'), ('ACTIVE', 'INSPECTION'), ('ACTIVE', 'CLOSED'),
        ('OVERDUE', 'INSPECTION'), ('OVERDUE', 'CLOSED'),
        ('INSPECTION', 'CLOSED')
    ) THEN
        RAISE EXCEPTION 'Аренда %: нельзя перейти из статуса % в статус %', OLD.id, OLD.status, NEW.status;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER rental_status_trg BEFORE UPDATE OF status ON rental
    FOR EACH ROW EXECUTE FUNCTION check_rental_status();

CREATE FUNCTION sharely_core.check_act_rental() RETURNS trigger AS $$
DECLARE
    v_status VARCHAR;
BEGIN
    SELECT status INTO v_status FROM sharely_core.rental WHERE id = NEW.rental_id;
    IF NEW.act_type = 'ISSUE' AND v_status <> 'CONFIRMED' THEN
        RAISE EXCEPTION 'Акт выдачи возможен только по подтвержденной брони (статус %)', v_status;
    END IF;
    IF NEW.act_type = 'RETURN' AND v_status NOT IN ('ACTIVE', 'OVERDUE') THEN
        RAISE EXCEPTION 'Акт приема возможен только по выданной аренде (статус %)', v_status;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER handover_act_rental_trg BEFORE INSERT ON handover_act
    FOR EACH ROW EXECUTE FUNCTION check_act_rental();

CREATE FUNCTION sharely_core.check_inspection_rental() RETURNS trigger AS $$
BEGIN
    IF (SELECT status FROM sharely_core.rental WHERE id = NEW.rental_id) <> 'INSPECTION' THEN
        RAISE EXCEPTION 'Техосмотр возможен только для аренды в статусе INSPECTION';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER inspection_rental_trg BEFORE INSERT ON inspection
    FOR EACH ROW EXECUTE FUNCTION check_inspection_rental();

CREATE FUNCTION sharely_core.fill_damage_amount() RETURNS trigger AS $$
BEGIN
    IF (SELECT finished_at FROM sharely_core.inspection WHERE id = NEW.inspection_id) IS NOT NULL THEN
        RAISE EXCEPTION 'Техосмотр % уже завершен', NEW.inspection_id;
    END IF;
    IF NEW.amount IS NULL THEN
        SELECT amount * NEW.quantity INTO NEW.amount
        FROM sharely_core.damage_price WHERE id = NEW.damage_price_id;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER damage_item_amount_trg BEFORE INSERT OR UPDATE ON damage_item
    FOR EACH ROW EXECUTE FUNCTION fill_damage_amount();

CREATE FUNCTION sharely_core.sync_transfer() RETURNS trigger AS $$
DECLARE
    v_unit sharely_core.equipment_unit%ROWTYPE;
BEGIN
    SELECT * INTO v_unit FROM sharely_core.equipment_unit WHERE id = NEW.unit_id FOR UPDATE;
    IF TG_OP = 'INSERT' THEN
        IF v_unit.point_id <> NEW.from_point_id OR v_unit.status <> 'READY' THEN
            RAISE EXCEPTION 'Единица % не готова к перемещению из пункта %', NEW.unit_id, NEW.from_point_id;
        END IF;
        IF EXISTS (SELECT 1 FROM sharely_core.transfer AS t
                   JOIN sharely_core.equipment_unit AS u ON u.id = t.unit_id
                   WHERE u.model_id = v_unit.model_id AND t.to_point_id = NEW.to_point_id
                     AND t.status IN ('CREATED', 'SENT')) THEN
            RAISE EXCEPTION 'В пункт % уже идет перемещение этой модели', NEW.to_point_id;
        END IF;
        UPDATE sharely_core.equipment_unit SET status = 'TRANSFER_RESERVED' WHERE id = NEW.unit_id;
        RETURN NEW;
    END IF;
    IF NEW.status = OLD.status THEN
        RETURN NEW;
    END IF;
    IF NOT (OLD.status, NEW.status) IN (('CREATED', 'SENT'), ('CREATED', 'CANCELLED'), ('SENT', 'RECEIVED')) THEN
        RAISE EXCEPTION 'Перемещение %: нельзя перейти из % в %', OLD.id, OLD.status, NEW.status;
    END IF;
    IF NEW.status = 'SENT' THEN
        UPDATE sharely_core.equipment_unit SET status = 'IN_TRANSIT' WHERE id = NEW.unit_id;
    ELSIF NEW.status = 'RECEIVED' THEN
        UPDATE sharely_core.equipment_unit SET status = 'READY', point_id = NEW.to_point_id WHERE id = NEW.unit_id;
    ELSIF NEW.status = 'CANCELLED' THEN
        UPDATE sharely_core.equipment_unit SET status = 'READY' WHERE id = NEW.unit_id;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER transfer_sync_trg BEFORE INSERT OR UPDATE OF status ON transfer
    FOR EACH ROW EXECUTE FUNCTION sync_transfer();

CREATE FUNCTION sharely_core.touch_setting() RETURNS trigger AS $$
BEGIN
    NEW.updated_at := NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER setting_touch_trg BEFORE UPDATE ON setting
    FOR EACH ROW EXECUTE FUNCTION touch_setting();

CREATE FUNCTION sharely_payment.check_refund() RETURNS trigger AS $$
DECLARE
    v_orig     sharely_payment.payment%ROWTYPE;
    v_refunded NUMERIC;
BEGIN
    IF NEW.type <> 'REFUND' THEN
        RETURN NEW;
    END IF;
    SELECT * INTO v_orig FROM sharely_payment.payment WHERE id = NEW.refund_of_id FOR UPDATE;
    IF v_orig.type = 'REFUND' OR v_orig.status <> 'SUCCEEDED' OR v_orig.rental_id <> NEW.rental_id THEN
        RAISE EXCEPTION 'Возврат возможен только по успешному платежу той же аренды';
    END IF;
    SELECT COALESCE(SUM(amount), 0) INTO v_refunded
    FROM sharely_payment.payment
    WHERE refund_of_id = NEW.refund_of_id AND status <> 'FAILED' AND id <> NEW.id;
    IF v_refunded + NEW.amount > v_orig.amount THEN
        RAISE EXCEPTION 'Сумма возвратов (%) больше исходного платежа (%)', v_refunded + NEW.amount, v_orig.amount;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER payment_refund_trg BEFORE INSERT OR UPDATE OF amount, refund_of_id ON sharely_payment.payment
    FOR EACH ROW EXECUTE FUNCTION sharely_payment.check_refund();

CREATE FUNCTION sharely_rating.forbid_change() RETURNS trigger AS $$
BEGIN
    RAISE EXCEPTION 'Записи таблицы % нельзя изменять или удалять', TG_TABLE_NAME;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER rating_event_readonly_trg BEFORE UPDATE OR DELETE ON sharely_rating.rating_event
    FOR EACH ROW EXECUTE FUNCTION sharely_rating.forbid_change();

CREATE FUNCTION sharely_rating.check_review_rental() RETURNS trigger AS $$
BEGIN
    IF (SELECT status FROM sharely_core.rental WHERE id = NEW.rental_id) <> 'CLOSED' THEN
        RAISE EXCEPTION 'Отзыв можно оставить только после завершения аренды';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER review_rental_trg BEFORE INSERT ON sharely_rating.review
    FOR EACH ROW EXECUTE FUNCTION sharely_rating.check_review_rental();

RESET search_path;
