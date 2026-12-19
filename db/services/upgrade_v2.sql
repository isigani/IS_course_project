-- Обновление уже созданных баз сервисов до версии с исправлениями (если база поднималась раньше).
-- Безопасно запускать повторно. Запуск в каждой базе:
--   psql -U payment -d payment -f upgrade_v2.sql   (и так же для rating, notify)
\set ON_ERROR_STOP on

CREATE TABLE IF NOT EXISTS event_outbox (
    id              BIGSERIAL PRIMARY KEY,
    event_type      VARCHAR(40)  NOT NULL,
    payload         JSONB        NOT NULL,
    attempts        INTEGER      NOT NULL DEFAULT 0,
    next_attempt_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    sent_at         TIMESTAMPTZ,
    last_error      VARCHAR(500),
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);
ALTER TABLE event_outbox ADD COLUMN IF NOT EXISTS rejected_at TIMESTAMPTZ;
DROP INDEX IF EXISTS event_outbox_pending_idx;
CREATE INDEX event_outbox_pending_idx ON event_outbox (next_attempt_at) WHERE sent_at IS NULL AND rejected_at IS NULL;

CREATE TABLE IF NOT EXISTS processed_event (
    event_key    VARCHAR(100) PRIMARY KEY,
    processed_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS user_state (
    user_id    BIGINT      PRIMARY KEY,
    role       VARCHAR(10) NOT NULL,
    blocked    BOOLEAN     NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Только для базы payment: тип DEBT и проверка суммы возвратов.
DO $$
BEGIN
    IF to_regclass('payment') IS NOT NULL THEN
        ALTER TABLE payment DROP CONSTRAINT IF EXISTS payment_type_check;
        ALTER TABLE payment ADD CONSTRAINT payment_type_check
            CHECK (type IN ('RENT', 'EXTENSION', 'BUYOUT', 'REFUND', 'DEBT'));
        CREATE OR REPLACE FUNCTION check_refund() RETURNS trigger AS $f$
        DECLARE
            v_orig     payment%ROWTYPE;
            v_refunded NUMERIC;
        BEGIN
            IF NEW.type <> 'REFUND' THEN
                RETURN NEW;
            END IF;
            SELECT * INTO v_orig FROM payment WHERE id = NEW.refund_of_id FOR UPDATE;
            IF v_orig.type = 'REFUND' OR v_orig.status <> 'SUCCEEDED' OR v_orig.rental_id <> NEW.rental_id THEN
                RAISE EXCEPTION 'Возврат возможен только по успешному платежу той же аренды';
            END IF;
            SELECT COALESCE(SUM(amount), 0) INTO v_refunded
            FROM payment
            WHERE refund_of_id = NEW.refund_of_id AND status <> 'FAILED' AND id <> NEW.id;
            IF v_refunded + NEW.amount > v_orig.amount THEN
                RAISE EXCEPTION 'Сумма возвратов (%) больше исходного платежа (%)', v_refunded + NEW.amount, v_orig.amount;
            END IF;
            RETURN NEW;
        END;
        $f$ LANGUAGE plpgsql;
        DROP TRIGGER IF EXISTS payment_refund_trg ON payment;
        CREATE TRIGGER payment_refund_trg BEFORE INSERT OR UPDATE OF amount, refund_of_id ON payment
            FOR EACH ROW EXECUTE FUNCTION check_refund();
    END IF;
END $$;
