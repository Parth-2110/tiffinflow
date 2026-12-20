CREATE TABLE refresh_token (
                               id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

                               customer_id BIGINT REFERENCES customer(id),
                               admin_id BIGINT REFERENCES admin(id),

                               token_hash VARCHAR(64) NOT NULL UNIQUE,

                               expires_at TIMESTAMPTZ NOT NULL,
                               revoked_at TIMESTAMPTZ,

                               created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                               CONSTRAINT chk_refresh_token_owner
                                   CHECK (
                                       (customer_id IS NOT NULL AND admin_id IS NULL)
                                           OR
                                       (customer_id IS NULL AND admin_id IS NOT NULL)
                                       )
);

CREATE INDEX idx_refresh_token_customer
    ON refresh_token(customer_id);

CREATE INDEX idx_refresh_token_admin
    ON refresh_token(admin_id);