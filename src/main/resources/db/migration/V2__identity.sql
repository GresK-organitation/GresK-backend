-- Identidad: cuentas, sesiones y los dos perfiles que puede tener una cuenta.

-- ── Cuentas y sesiones (account) ────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE accounts (
    id            UUID         NOT NULL,
    email         VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    status        VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    version       BIGINT       NOT NULL DEFAULT 0,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_accounts PRIMARY KEY (id),
    CONSTRAINT uq_accounts_email UNIQUE (email),
    CONSTRAINT ck_accounts_status CHECK (status IN ('PENDING', 'DELETED', 'ACTIVE', 'SUSPENDED'))
);

CREATE INDEX idx_accounts_status ON accounts (status);

COMMENT ON TABLE accounts IS 'Credenciales y estado de cada cuenta. El perfil de fan o de promotora cuelga de ella.';

CREATE TABLE account_roles (
    account_id UUID        NOT NULL,
    role       VARCHAR(50) NOT NULL,

    CONSTRAINT pk_account_roles PRIMARY KEY (account_id, role),
    CONSTRAINT fk_account_roles_account FOREIGN KEY (account_id) REFERENCES accounts (id) ON DELETE CASCADE,
    CONSTRAINT ck_account_roles_role CHECK (role IN ('USER', 'ARTIST', 'PROMOTER', 'ADMIN'))
);

COMMENT ON TABLE account_roles IS 'Roles de cada cuenta; son los que viajan en el token.';

CREATE TABLE refresh_tokens (
    id           UUID         NOT NULL,
    account_id   UUID         NOT NULL,
    token_hash   VARCHAR(64)  NOT NULL,
    family_id    UUID         NOT NULL,
    expires_at   TIMESTAMPTZ  NOT NULL,
    revoked_at   TIMESTAMPTZ,
    created_at   TIMESTAMPTZ  NOT NULL,
    last_used_at TIMESTAMPTZ,
    user_agent   VARCHAR(255),
    version      BIGINT       NOT NULL DEFAULT 0,

    CONSTRAINT pk_refresh_tokens PRIMARY KEY (id),
    CONSTRAINT uq_refresh_tokens_hash UNIQUE (token_hash),
    CONSTRAINT fk_refresh_tokens_account FOREIGN KEY (account_id) REFERENCES accounts (id) ON DELETE CASCADE
);

CREATE INDEX idx_refresh_tokens_account ON refresh_tokens (account_id);
CREATE INDEX idx_refresh_tokens_expires ON refresh_tokens (expires_at);
CREATE INDEX idx_refresh_tokens_family ON refresh_tokens (family_id);

COMMENT ON TABLE refresh_tokens IS 'Sesiones abiertas. Solo se guarda el hash del token; family_id agrupa las rotaciones de una misma sesión.';

-- ── Fans (user) ─────────────────────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE users (
    id              UUID         NOT NULL,
    account_id      UUID         NOT NULL,
    email           VARCHAR(255) NOT NULL,
    name            VARCHAR(100) NOT NULL,
    description     VARCHAR(600),
    avatar_asset_id VARCHAR(255),
    city            VARCHAR(100) NOT NULL,
    tier            VARCHAR(20)  NOT NULL DEFAULT 'FREE',
    loyalty_points  INTEGER      NOT NULL DEFAULT 0,
    version         BIGINT       NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uq_users_account UNIQUE (account_id),
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT fk_users_account FOREIGN KEY (account_id) REFERENCES accounts (id) ON DELETE CASCADE,
    CONSTRAINT ck_users_tier CHECK (tier IN ('FREE', 'PREMIUM')),
    CONSTRAINT ck_users_loyalty_points CHECK (loyalty_points >= 0)
);

CREATE INDEX idx_users_tier ON users (tier);

COMMENT ON TABLE users IS 'Perfil de fan.';

CREATE TABLE user_genres (
    user_id UUID        NOT NULL,
    genre   VARCHAR(50) NOT NULL,

    CONSTRAINT pk_user_genres PRIMARY KEY (user_id, genre),
    CONSTRAINT fk_user_genres_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT ck_user_genres_genre CHECK (genre IN (
        'ROCK', 'POP', 'TECHNO', 'REGGAETON', 'HIP_HOP', 'HOUSE', 'INDIE', 'METAL', 'TRAP', 'JAZZ', 'CLASSICAL',
        'FLAMENCO', 'R_AND_B', 'PUNK', 'LATIN_JAZZ', 'ELECTRONIC', 'SURPRISE'))
);

COMMENT ON TABLE user_genres IS 'Géneros favoritos de un fan.';

CREATE TABLE user_roles (
    user_id UUID        NOT NULL,
    role    VARCHAR(50) NOT NULL,

    CONSTRAINT pk_user_roles PRIMARY KEY (user_id, role),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT ck_user_roles_role CHECK (role IN ('USER', 'ARTIST', 'PROMOTER', 'ADMIN'))
);

COMMENT ON TABLE user_roles IS 'Roles copiados en el perfil del fan.';

-- ── Promotoras (promoter) ───────────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE promoters (
    id            UUID         NOT NULL,
    account_id    UUID         NOT NULL,
    email         VARCHAR(255) NOT NULL,
    name          VARCHAR(100) NOT NULL,
    description   VARCHAR(600),
    logo_asset_id VARCHAR(255),
    street        VARCHAR(255) NOT NULL,
    city          VARCHAR(100) NOT NULL,
    country       VARCHAR(100) NOT NULL,
    phone         VARCHAR(50),
    website       VARCHAR(255),
    version       BIGINT       NOT NULL DEFAULT 0,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_promoters PRIMARY KEY (id),
    CONSTRAINT uq_promoters_account UNIQUE (account_id),
    CONSTRAINT uq_promoters_email UNIQUE (email),
    CONSTRAINT fk_promoters_account FOREIGN KEY (account_id) REFERENCES accounts (id) ON DELETE CASCADE
);

CREATE INDEX idx_promoters_city ON promoters (city);

COMMENT ON TABLE promoters IS 'Perfil de promotora.';

CREATE TABLE promoter_genres (
    promoter_id UUID        NOT NULL,
    genre       VARCHAR(50) NOT NULL,

    CONSTRAINT pk_promoter_genres PRIMARY KEY (promoter_id, genre),
    CONSTRAINT fk_promoter_genres_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE CASCADE,
    CONSTRAINT ck_promoter_genres_genre CHECK (genre IN (
        'ROCK', 'POP', 'TECHNO', 'REGGAETON', 'HIP_HOP', 'HOUSE', 'INDIE', 'METAL', 'TRAP', 'JAZZ', 'CLASSICAL',
        'FLAMENCO', 'R_AND_B', 'PUNK', 'LATIN_JAZZ', 'ELECTRONIC', 'SURPRISE'))
);

CREATE INDEX idx_promoter_genres_genre ON promoter_genres (genre);

COMMENT ON TABLE promoter_genres IS 'Géneros que programa una promotora.';
