CREATE TABLE passport_access (
    id        BIGSERIAL PRIMARY KEY,
    client_id BIGINT      NOT NULL REFERENCES client_profile (id),
    viewer_id BIGINT      NOT NULL REFERENCES app_user (id),
    rental_id BIGINT      NOT NULL REFERENCES rental (id),
    viewed_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX passport_access_client_idx ON passport_access (client_id, viewed_at DESC);

CREATE TRIGGER passport_access_readonly_trg BEFORE UPDATE OR DELETE ON passport_access
    FOR EACH ROW EXECUTE FUNCTION forbid_change();
