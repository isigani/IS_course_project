-- База сервиса sharely-rating, когда он развернут отдельно от ядра.
-- Клиенты, аренды и справочник уровней доверия живут в ядре. Сервис держит их копии:
--   client_rating  — рейтинг (ведет сам сервис) и блокировка бронирования (присылает ядро, CLIENT_SYNC);
--   rental_client  — чья аренда и закрыта ли она (RATING_CHANGE / RENTAL_CLOSED);
--   trust_level, setting — справочники с теми же значениями, что в ядре.
-- Изменения рейтинга и отзывы сервис отправляет обратно в ядро (CLIENT_RATING / REVIEW_SYNC).
\set ON_ERROR_STOP on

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

CREATE TABLE setting (
    id          BIGSERIAL PRIMARY KEY,
    key         VARCHAR(64)  NOT NULL UNIQUE,
    value       VARCHAR(500) NOT NULL,
    value_type  VARCHAR(7)   NOT NULL CHECK (value_type IN ('INT', 'DECIMAL', 'BOOL', 'STRING')),
    description VARCHAR(300)
);

CREATE FUNCTION get_setting_num(p_key VARCHAR) RETURNS NUMERIC AS $$
    SELECT value::NUMERIC FROM setting WHERE key = p_key;
$$ LANGUAGE sql STABLE;

CREATE TABLE client_rating (
    client_id             BIGINT      PRIMARY KEY,
    user_id               BIGINT      NOT NULL UNIQUE,
    rating                SMALLINT    NOT NULL DEFAULT 50 CHECK (rating BETWEEN 0 AND 100),
    booking_blocked_until TIMESTAMPTZ
);

CREATE TABLE rental_client (
    rental_id BIGINT  PRIMARY KEY,
    client_id BIGINT  NOT NULL REFERENCES client_rating (client_id),
    closed    BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE rating_event (
    id           BIGSERIAL PRIMARY KEY,
    client_id    BIGINT      NOT NULL REFERENCES client_rating (client_id),
    rental_id    BIGINT,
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
CREATE INDEX rating_event_client_idx ON rating_event (client_id);
CREATE INDEX rating_event_rental_idx ON rating_event (rental_id);

CREATE FUNCTION forbid_change() RETURNS trigger AS $$
BEGIN
    RAISE EXCEPTION 'Записи таблицы % нельзя изменять или удалять', TG_TABLE_NAME;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER rating_event_readonly_trg BEFORE UPDATE OR DELETE ON rating_event
    FOR EACH ROW EXECUTE FUNCTION forbid_change();

-- Проверку «отзыв только по закрытой аренде» теперь делает ReviewService по rental_client.closed.
CREATE TABLE review (
    id         BIGSERIAL PRIMARY KEY,
    rental_id  BIGINT      NOT NULL,
    score      SMALLINT    NOT NULL CHECK (score BETWEEN 1 AND 5),
    text       VARCHAR(2000),
    hidden     BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE UNIQUE INDEX review_visible_uq ON review (rental_id) WHERE NOT hidden;

INSERT INTO trust_level (id, code, name, min_rating, max_rating, deposit_coef, max_days,
                         max_active_rentals, max_cost_class, discount_percent) VALUES
    (1, 'BLOCKED',  'Заблокирован',  0,   9, 1.50,  0, 0, NULL, 0),
    (2, 'LIMITED',  'Ограниченный', 10,  29, 1.50,  3, 1, 'A',  0),
    (3, 'BASIC',    'Базовый',      30,  59, 1.00,  7, 2, 'B',  0),
    (4, 'RELIABLE', 'Надежный',     60,  84, 0.70, 14, 3, 'C',  5),
    (5, 'PREMIUM',  'Премиум',      85, 100, 0.50, 30, 5, 'C', 10);

INSERT INTO setting (key, value, value_type, description) VALUES
    ('rating.on_time',          '3',    'INT',     'Аренда завершена вовремя, без замечаний'),
    ('rating.late_cancel',      '-2',   'INT',     'Отмена менее чем за 24 часа до начала'),
    ('rating.no_show',          '-5',   'INT',     'Неявка за оборудованием'),
    ('rating.overdue',          '-5',   'INT',     'Каждые сутки просрочки возврата'),
    ('rating.overdue_max',      '-20',  'INT',     'Максимальный штраф за просрочку за одну аренду'),
    ('rating.dirt',             '-5',   'INT',     'Загрязнение'),
    ('rating.minor_damage',     '-10',  'INT',     'Незначительное повреждение'),
    ('rating.major_damage',     '-25',  'INT',     'Существенное повреждение'),
    ('rating.not_returned',     '-40',  'INT',     'Невозврат оборудования'),
    ('rating.buyout',           '3',    'INT',     'Аренда завершена выкупом');

\ir outbox.sql
