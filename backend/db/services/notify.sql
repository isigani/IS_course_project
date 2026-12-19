-- База сервиса sharely-notify, когда он развернут отдельно от ядра.
-- user_id ссылается на app_user ядра, поэтому внешнего ключа нет.
\set ON_ERROR_STOP on

CREATE TABLE notification (
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT       NOT NULL,
    channel    VARCHAR(7)   NOT NULL CHECK (channel IN ('EMAIL', 'CABINET')),
    type       VARCHAR(40)  NOT NULL,
    title      VARCHAR(200) NOT NULL,
    body       TEXT         NOT NULL,
    status     VARCHAR(6)   NOT NULL DEFAULT 'NEW' CHECK (status IN ('NEW', 'SENT', 'READ', 'FAILED')),
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    read_at    TIMESTAMPTZ,
    CHECK ((status = 'READ') = (read_at IS NOT NULL))
);
CREATE INDEX notification_user_idx ON notification (user_id, created_at DESC);

\ir outbox.sql
