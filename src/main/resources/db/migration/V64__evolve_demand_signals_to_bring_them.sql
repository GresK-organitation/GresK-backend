-- ─────────────────────────────────────────────────────────────────────────
-- V64: Bring Them — evoluciona artist_demand_signals de toggle efímero a
-- agregado con ciclo de vida (ACTIVE/WITHDRAWN), ciudad normalizada
-- (geo_cities) y umbrales de demanda por ciudad para el flywheel B2B.
--
-- El toggle anterior borraba la fila al desactivar; eso permitía inflar el
-- "momentum" (DiscoveryScoreFormulas) con off/on repetido y destruía el
-- histórico necesario para argumentar demanda ante un promotor. A partir de
-- aquí la fila nunca se borra por el toggle: cambia de estado.
-- ─────────────────────────────────────────────────────────────────────────

CREATE TABLE geo_cities (
    id            UUID              NOT NULL,
    slug          VARCHAR(150)      NOT NULL,
    display_name  VARCHAR(150)      NOT NULL,
    country_code  CHAR(2)           NOT NULL,
    latitude      DOUBLE PRECISION  NOT NULL,
    longitude     DOUBLE PRECISION  NOT NULL,
    population    BIGINT,
    created_at    TIMESTAMPTZ       NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_geo_cities PRIMARY KEY (id),
    CONSTRAINT uq_geo_cities_slug UNIQUE (slug)
);

CREATE INDEX idx_geo_cities_country_slug ON geo_cities (country_code, slug);

ALTER TABLE artist_demand_signals
    ADD COLUMN city_slug          VARCHAR(150),
    ADD COLUMN country_code       CHAR(2),
    ADD COLUMN latitude           DOUBLE PRECISION,
    ADD COLUMN longitude          DOUBLE PRECISION,
    ADD COLUMN geo_city_id        UUID,
    ADD COLUMN source             VARCHAR(30) NOT NULL DEFAULT 'ARTIST_PROFILE',
    ADD COLUMN status             VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    ADD COLUMN withdrawn_at       TIMESTAMPTZ,
    ADD COLUMN reactivation_count INT NOT NULL DEFAULT 0,
    ADD COLUMN first_raised_at    TIMESTAMPTZ,
    ADD COLUMN updated_at         TIMESTAMPTZ;

-- Backfill: first_raised_at = momento del alta original.
UPDATE artist_demand_signals SET first_raised_at = created_at WHERE first_raised_at IS NULL;

-- Backfill best-effort del slug (sin depender de la extensión unaccent).
-- Es una migración de una sola vez; la fuente de verdad en tiempo real es
-- CitySlug.fromRaw en Java. Las filas que no encajen con geo_cities quedan
-- con geo_city_id NULL y se reportan como "unresolved" en el heatmap, no se
-- pierden ni se bloquean.
UPDATE artist_demand_signals
SET city_slug = trim(both '-' from regexp_replace(lower(trim(city)), '[^a-z0-9]+', '-', 'g'))
WHERE city_slug IS NULL;

ALTER TABLE artist_demand_signals ALTER COLUMN city_slug SET NOT NULL;
ALTER TABLE artist_demand_signals ALTER COLUMN first_raised_at SET NOT NULL;

ALTER TABLE artist_demand_signals
    ADD CONSTRAINT chk_demand_signal_status CHECK (status IN ('ACTIVE', 'WITHDRAWN')),
    ADD CONSTRAINT chk_demand_signal_source CHECK (source IN ('ARTIST_PROFILE', 'DISCOVERY_LIST', 'HEATMAP', 'SHARED_LINK', 'UNKNOWN')),
    ADD CONSTRAINT fk_demand_signal_geo_city FOREIGN KEY (geo_city_id) REFERENCES geo_cities (id);

CREATE INDEX idx_demand_signals_artist_city_status ON artist_demand_signals (artist_id, city_slug, status);
CREATE INDEX idx_demand_signals_user_created        ON artist_demand_signals (user_id, created_at);
CREATE INDEX idx_demand_signals_artist_status_raised ON artist_demand_signals (artist_id, status, first_raised_at);

CREATE TABLE artist_city_demand_thresholds (
    id                        UUID         NOT NULL,
    artist_id                 UUID         NOT NULL,
    city_slug                 VARCHAR(150) NOT NULL,
    threshold                 INT          NOT NULL,
    active_count_at_crossing  BIGINT       NOT NULL,
    reached_at                TIMESTAMPTZ  NOT NULL,

    CONSTRAINT pk_artist_city_demand_thresholds PRIMARY KEY (id),
    CONSTRAINT fk_city_demand_threshold_artist FOREIGN KEY (artist_id) REFERENCES artists (id) ON DELETE CASCADE,
    CONSTRAINT uq_city_demand_threshold UNIQUE (artist_id, city_slug, threshold)
);

ALTER TABLE artist_discovery_profile
    ADD COLUMN top_demand_city       VARCHAR(150),
    ADD COLUMN top_demand_city_votes INT NOT NULL DEFAULT 0;
