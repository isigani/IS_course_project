-- Исходящие события сервиса в ядро (см. sharely-common: OutgoingEvents / OutgoingEventDispatcher).
CREATE TABLE event_outbox (
    id              BIGSERIAL PRIMARY KEY,
    event_type      VARCHAR(40)  NOT NULL,
    payload         JSONB        NOT NULL,
    attempts        INTEGER      NOT NULL DEFAULT 0,
    next_attempt_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    sent_at         TIMESTAMPTZ,
    last_error      VARCHAR(500),
    rejected_at     TIMESTAMPTZ,  -- ядро отклонило событие (400/422): повторять бессмысленно
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);
CREATE INDEX event_outbox_pending_idx ON event_outbox (next_attempt_at) WHERE sent_at IS NULL AND rejected_at IS NULL;

-- Уже обработанные входящие события от ядра (повторная доставка пропускается).
CREATE TABLE processed_event (
    event_key    VARCHAR(100) PRIMARY KEY,
    processed_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- Блокировка и роль пользователей (событие USER_STATE из ядра). Токен заблокированного пользователя
-- или токен со старой ролью сервис отклоняет сразу, не дожидаясь, пока токен истечет.
CREATE TABLE user_state (
    user_id    BIGINT      PRIMARY KEY,
    role       VARCHAR(10) NOT NULL,
    blocked    BOOLEAN     NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
