CREATE TABLE sharely_core.passport_access (
    id        BIGSERIAL PRIMARY KEY,
    client_id BIGINT      NOT NULL REFERENCES sharely_core.client_profile (id),
    viewer_id BIGINT      NOT NULL REFERENCES sharely_core.app_user (id),
    rental_id BIGINT      NOT NULL REFERENCES sharely_core.rental (id),
    viewed_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX passport_access_client_idx ON sharely_core.passport_access (client_id, viewed_at DESC);

CREATE TRIGGER passport_access_readonly_trg BEFORE UPDATE OR DELETE ON sharely_core.passport_access
    FOR EACH ROW EXECUTE FUNCTION sharely_rating.forbid_change();
