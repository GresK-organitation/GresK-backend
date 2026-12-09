-- ─────────────────────────────────────────────────────────────────────────
-- V55: perfil privado de un promotor sobre un recinto del catálogo global
-- (contacto, notas internas, tags) — no confundir con la ficha técnica del
-- propio recinto en `venues`, que es compartida por todos los promotores.
-- ─────────────────────────────────────────────────────────────────────────

CREATE TABLE promoter_venue_profiles (
    id              UUID         NOT NULL,
    promoter_id     UUID         NOT NULL,
    venue_id        UUID         NOT NULL,

    contact_name    VARCHAR(255),
    contact_phone   VARCHAR(50),
    contact_email   VARCHAR(255),
    internal_notes  TEXT,
    tags            JSONB        NOT NULL DEFAULT '[]'::jsonb,

    created_at      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_promoter_venue_profiles PRIMARY KEY (id),
    CONSTRAINT fk_pvp_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE CASCADE,
    CONSTRAINT fk_pvp_venue    FOREIGN KEY (venue_id)    REFERENCES venues (id)     ON DELETE CASCADE,
    CONSTRAINT uq_pvp_promoter_venue UNIQUE (promoter_id, venue_id)
);

CREATE INDEX idx_pvp_promoter_id ON promoter_venue_profiles (promoter_id);
