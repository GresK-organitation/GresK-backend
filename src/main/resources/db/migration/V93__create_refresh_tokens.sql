-- Sesiones: un refresh token por fila. Se guarda su SHA-256, nunca el token.
-- Todos los que salen de un mismo inicio de sesión comparten family_id.
CREATE TABLE refresh_tokens (
    id           UUID        NOT NULL,
    account_id   UUID        NOT NULL,
    token_hash   VARCHAR(64) NOT NULL,
    family_id    UUID        NOT NULL,
    expires_at   TIMESTAMPTZ NOT NULL,
    revoked_at   TIMESTAMPTZ,
    created_at   TIMESTAMPTZ NOT NULL,
    last_used_at TIMESTAMPTZ,
    user_agent   VARCHAR(255),
    version      BIGINT      NOT NULL DEFAULT 0,

    CONSTRAINT pk_refresh_tokens         PRIMARY KEY (id),
    CONSTRAINT uq_refresh_tokens_hash    UNIQUE (token_hash),
    CONSTRAINT fk_refresh_tokens_account FOREIGN KEY (account_id) REFERENCES accounts (id) ON DELETE CASCADE
);

CREATE INDEX idx_refresh_tokens_account ON refresh_tokens (account_id);
CREATE INDEX idx_refresh_tokens_family  ON refresh_tokens (family_id);
CREATE INDEX idx_refresh_tokens_expires ON refresh_tokens (expires_at);
