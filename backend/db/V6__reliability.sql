-- V6: надежность межсервисных событий, продления, погашение задолженности.

-- Уже обработанные входящие события (POST /api/events). Ядро повторяет доставку,
-- если не дождалось ответа, поэтому повтор с тем же ключом просто пропускается.
CREATE TABLE processed_event (
    event_key    VARCHAR(100) PRIMARY KEY,
    processed_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- Новый тип платежа: погашение задолженности клиента.
ALTER TABLE payment DROP CONSTRAINT payment_type_check;
ALTER TABLE payment ADD CONSTRAINT payment_type_check
    CHECK (type IN ('RENT', 'EXTENSION', 'BUYOUT', 'REFUND', 'DEBT'));

-- Чем закончился запрос на продление (событие CREATE_PAYMENT с type = EXTENSION).
--   APPLIED  — оплачено и аренда продлена;
--   REFUNDED — оплачено, но продлить нельзя (даты заняты, есть более позднее продление) — деньги возвращены;
--   EXPIRED  — не оплачено за время брони, платеж отменен. Если оплата все же пройдет, деньги вернутся.
CREATE TABLE extension_request (
    event_id   BIGINT      PRIMARY KEY REFERENCES outbox_event (id),
    rental_id  BIGINT      NOT NULL REFERENCES rental (id),
    status     VARCHAR(8)  NOT NULL CHECK (status IN ('APPLIED', 'REFUNDED', 'EXPIRED')),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX extension_request_rental_idx ON extension_request (rental_id);

-- Перенос старых запросов: раньше «уже применено» определялось сравнением дат.
INSERT INTO extension_request (event_id, rental_id, status)
SELECT e.id, r.id,
       CASE
           WHEN EXISTS (SELECT 1 FROM outbox_event x
                        WHERE x.event_type = 'REFUND_PAYMENT' AND x.payload ->> 'extension_event' = e.id::TEXT)
               THEN 'REFUNDED'
           WHEN p.status = 'SUCCEEDED' THEN 'APPLIED'
           ELSE 'EXPIRED'
       END
FROM outbox_event e
JOIN rental r ON r.id = (e.payload ->> 'rental_id')::BIGINT
LEFT JOIN payment p ON p.idempotency_key = 'outbox-' || e.id
WHERE e.target = 'PAYMENT' AND e.event_type = 'CREATE_PAYMENT' AND e.payload ->> 'type' = 'EXTENSION'
  AND ((e.payload ->> 'end_date')::DATE <= r.end_date
       OR EXISTS (SELECT 1 FROM outbox_event x
                  WHERE x.event_type = 'REFUND_PAYMENT' AND x.payload ->> 'extension_event' = e.id::TEXT));

-- Оплаты задолженности, которые ядро уже зачло (один платеж — одна запись).
CREATE TABLE debt_payment (
    payment_id BIGINT        PRIMARY KEY REFERENCES payment (id),
    client_id  BIGINT        NOT NULL REFERENCES client_profile (id),
    applied    NUMERIC(12,2) NOT NULL CHECK (applied >= 0),
    refunded   NUMERIC(12,2) NOT NULL CHECK (refunded >= 0),
    created_at TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);
CREATE INDEX debt_payment_client_idx ON debt_payment (client_id);
