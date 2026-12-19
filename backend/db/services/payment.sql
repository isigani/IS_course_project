-- База сервиса sharely-payment, когда он развернут отдельно от ядра.
-- Таблицы rental и client_profile живут в ядре, поэтому внешних ключей на них нет:
-- владельца аренды сервис узнает из событий ядра и хранит в rental_owner.
\set ON_ERROR_STOP on

CREATE TABLE payment (
    id                BIGSERIAL PRIMARY KEY,
    rental_id         BIGINT        NOT NULL,
    type              VARCHAR(9)    NOT NULL CHECK (type IN ('RENT', 'EXTENSION', 'BUYOUT', 'REFUND', 'DEBT')),
    amount            NUMERIC(12,2) NOT NULL CHECK (amount > 0),
    status            VARCHAR(9)    NOT NULL DEFAULT 'PENDING'
                      CHECK (status IN ('PENDING', 'SUCCEEDED', 'FAILED')),
    refund_of_id      BIGINT        REFERENCES payment (id),
    stripe_payment_id VARCHAR(255)  UNIQUE,
    idempotency_key   VARCHAR(64)   NOT NULL UNIQUE,
    card_last4        CHAR(4)       CHECK (card_last4 ~ '^[0-9]{4}$'),
    created_at        TIMESTAMPTZ   NOT NULL DEFAULT NOW(),

    CHECK ((type = 'REFUND') = (refund_of_id IS NOT NULL))
);
CREATE INDEX payment_rental_idx ON payment (rental_id);
CREATE INDEX payment_refund_of_idx ON payment (refund_of_id) WHERE refund_of_id IS NOT NULL;

-- Возврат только по успешному платежу той же аренды и не больше исходной суммы (как в базе ядра).
CREATE FUNCTION check_refund() RETURNS trigger AS $$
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
$$ LANGUAGE plpgsql;

CREATE TRIGGER payment_refund_trg BEFORE INSERT OR UPDATE OF amount, refund_of_id ON payment
    FOR EACH ROW EXECUTE FUNCTION check_refund();

CREATE TABLE rental_owner (
    rental_id BIGINT PRIMARY KEY,
    user_id   BIGINT NOT NULL
);
CREATE INDEX rental_owner_user_idx ON rental_owner (user_id);

\ir outbox.sql
