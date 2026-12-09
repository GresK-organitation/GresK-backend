-- ─────────────────────────────────────────────────────────────────────────────
-- V62: módulo de Pasaporte Digital y Gamificación (MVP)
--
-- Ver auditoría de producto: el sello (passport_stamps) solo se emite a partir de
-- un check-in verificado (ticket escaneado en puerta, TicketUsedEvent), nunca desde
-- la compra — mitigación de fraude por check-ins falsos. Sin geolocalización ni
-- motor de badges configurable en esta primera versión.
-- ─────────────────────────────────────────────────────────────────────────────

CREATE TABLE digital_passports (
    user_id       UUID PRIMARY KEY,
    current_level VARCHAR(20) NOT NULL DEFAULT 'BRONZE',
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_passport_level CHECK (current_level IN ('BRONZE', 'SILVER', 'GOLD', 'PLATINUM'))
);

CREATE TABLE passport_stamps (
    id                       UUID PRIMARY KEY,
    user_id                  UUID NOT NULL,
    ticket_id                UUID NOT NULL UNIQUE,
    event_id                 UUID NOT NULL,
    venue_id                 UUID,
    venue_capacity_snapshot  INTEGER NOT NULL,
    poster_asset_id          VARCHAR(512),
    event_title              VARCHAR(255),
    venue_name               VARCHAR(255),
    venue_city               VARCHAR(100),
    event_date               TIMESTAMPTZ,
    issued_at                TIMESTAMPTZ NOT NULL DEFAULT now(),
    status                   VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    revocation_code          VARCHAR(50),
    revocation_detail        VARCHAR(500),
    CONSTRAINT chk_stamp_status CHECK (status IN ('ACTIVE', 'REVOKED'))
);

CREATE INDEX idx_passport_stamps_user_status ON passport_stamps (user_id, status);
CREATE INDEX idx_passport_stamps_event ON passport_stamps (event_id);

CREATE TABLE cultural_badges (
    id                UUID PRIMARY KEY,
    user_id           UUID NOT NULL,
    badge_type        VARCHAR(30) NOT NULL,
    earned_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    criteria_snapshot VARCHAR(500),
    CONSTRAINT chk_badge_type CHECK (badge_type IN ('FIRST_CONCERT', 'LOCAL_GUARDIAN', 'NOMAD')),
    CONSTRAINT uq_badge_per_user UNIQUE (user_id, badge_type)
);

CREATE TABLE early_access_configs (
    event_id  UUID PRIMARY KEY,
    enabled   BOOLEAN NOT NULL DEFAULT false,
    min_level VARCHAR(20) NOT NULL DEFAULT 'SILVER',
    quota     INTEGER NOT NULL DEFAULT 0,
    CONSTRAINT chk_early_access_level CHECK (min_level IN ('BRONZE', 'SILVER', 'GOLD', 'PLATINUM')),
    CONSTRAINT chk_early_access_quota CHECK (quota >= 0)
);

CREATE TABLE early_access_redemptions (
    id           UUID PRIMARY KEY,
    user_id      UUID NOT NULL,
    event_id     UUID NOT NULL,
    redeemed_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_redemption_per_user_event UNIQUE (user_id, event_id)
);

CREATE INDEX idx_early_access_redemptions_event ON early_access_redemptions (event_id);
