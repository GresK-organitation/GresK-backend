-- Descubrimiento de artistas, Bring Them y ADN musical.

-- ── Descubrimiento (discovery) ──────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE artist_discovery_profile (
    id                       UUID          NOT NULL,
    artist_id                UUID          NOT NULL,
    size_tier                VARCHAR(20)   NOT NULL DEFAULT 'NO_SPOTIFY',
    spotify_popularity       INTEGER,
    musicbrainz_id           VARCHAR(50),
    mb_country               VARCHAR(100),
    mb_city                  VARCHAR(100),
    mb_begin_year            INTEGER,
    gresk_review_count       INTEGER       NOT NULL DEFAULT 0,
    gresk_demand_count       INTEGER       NOT NULL DEFAULT 0,
    gresk_verified_attendees INTEGER       NOT NULL DEFAULT 0,
    known_by_count           INTEGER       NOT NULL DEFAULT 0,
    gresk_score              NUMERIC(5, 2) NOT NULL DEFAULT 0.0,
    has_upcoming_events      BOOLEAN       NOT NULL DEFAULT FALSE,
    next_event_date          DATE,
    next_event_city          VARCHAR(100),
    first_discovered_at      TIMESTAMPTZ   NOT NULL,
    calculated_at            TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version                  BIGINT        NOT NULL DEFAULT 0,

    CONSTRAINT pk_artist_discovery_profile PRIMARY KEY (id),
    CONSTRAINT uq_artist_discovery_profile_artist UNIQUE (artist_id),
    CONSTRAINT fk_artist_discovery_profile_artist FOREIGN KEY (artist_id) REFERENCES artists (id) ON DELETE CASCADE,
    CONSTRAINT ck_artist_discovery_profile_size_tier CHECK (size_tier IN (
        'NO_SPOTIFY', 'MICRO', 'SMALL', 'EMERGING', 'GROWING', 'ESTABLISHED')),
    CONSTRAINT ck_artist_discovery_profile_gresk_score CHECK (gresk_score BETWEEN 0 AND 10),
    CONSTRAINT ck_artist_discovery_profile_gresk_review_count CHECK (gresk_review_count >= 0),
    CONSTRAINT ck_artist_discovery_profile_gresk_demand_count CHECK (gresk_demand_count >= 0),
    CONSTRAINT ck_artist_discovery_profile_gresk_verified_attendees CHECK (gresk_verified_attendees >= 0),
    CONSTRAINT ck_artist_discovery_profile_known_by_count CHECK (known_by_count >= 0)
);

CREATE INDEX idx_artist_discovery_profile_geo ON artist_discovery_profile (mb_city, mb_country);
CREATE INDEX idx_artist_discovery_profile_gresk_score ON artist_discovery_profile (gresk_score DESC);
CREATE INDEX idx_artist_discovery_profile_size_tier ON artist_discovery_profile (size_tier);
CREATE INDEX idx_artist_discovery_profile_upcoming ON artist_discovery_profile (has_upcoming_events, next_event_date);

COMMENT ON TABLE artist_discovery_profile IS 'Tamaño, puntuación y actividad de cada artista para ordenar Explora. Lo recalcula un job.';

CREATE TABLE user_artist_discovery (
    id                     UUID        NOT NULL,
    user_id                UUID        NOT NULL,
    artist_id              UUID        NOT NULL,
    size_tier_at_discovery VARCHAR(20) NOT NULL,
    discovered_at          TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version                BIGINT      NOT NULL DEFAULT 0,

    CONSTRAINT pk_user_artist_discovery PRIMARY KEY (id),
    CONSTRAINT uq_user_artist_discovery_user_artist UNIQUE (user_id, artist_id),
    CONSTRAINT ck_user_artist_discovery_size_tier_at_discovery CHECK (size_tier_at_discovery IN (
        'NO_SPOTIFY', 'MICRO', 'SMALL', 'EMERGING', 'GROWING', 'ESTABLISHED'))
);

CREATE INDEX idx_user_artist_discovery_artist ON user_artist_discovery (artist_id);
CREATE INDEX idx_user_artist_discovery_user ON user_artist_discovery (user_id, discovered_at DESC);

COMMENT ON TABLE user_artist_discovery IS 'Artistas que ha descubierto un fan y qué tamaño tenían entonces.';

CREATE TABLE user_artist_discovery_sources (
    discovery_id UUID        NOT NULL,
    source       VARCHAR(20) NOT NULL,

    CONSTRAINT pk_user_artist_discovery_sources PRIMARY KEY (discovery_id, source),
    CONSTRAINT fk_user_artist_discovery_sources_discovery FOREIGN KEY (discovery_id) REFERENCES user_artist_discovery (id) ON DELETE CASCADE,
    CONSTRAINT ck_user_artist_discovery_sources_source CHECK (source IN ('SAVE', 'WANT', 'LISTEN', 'FICHA'))
);

COMMENT ON TABLE user_artist_discovery_sources IS 'De qué maneras descubrió un fan a un artista.';

-- ── Bring Them (discovery) ──────────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE geo_cities (
    id           UUID             NOT NULL,
    slug         VARCHAR(150)     NOT NULL,
    display_name VARCHAR(150)     NOT NULL,
    country_code VARCHAR(2)       NOT NULL,
    latitude     DOUBLE PRECISION NOT NULL,
    longitude    DOUBLE PRECISION NOT NULL,
    population   BIGINT,
    created_at   TIMESTAMPTZ      NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_geo_cities PRIMARY KEY (id),
    CONSTRAINT uq_geo_cities_slug UNIQUE (slug),
    CONSTRAINT ck_geo_cities_population CHECK (population >= 0)
);

CREATE INDEX idx_geo_cities_country_slug ON geo_cities (country_code, slug);

COMMENT ON TABLE geo_cities IS 'Catálogo de ciudades de Bring Them. Datos de referencia.';

CREATE TABLE artist_demand_signals (
    id                 UUID             NOT NULL,
    artist_id          UUID             NOT NULL,
    user_id            UUID             NOT NULL,
    city               VARCHAR(100)     NOT NULL,
    city_slug          VARCHAR(150)     NOT NULL,
    country_code       VARCHAR(2),
    latitude           DOUBLE PRECISION,
    longitude          DOUBLE PRECISION,
    geo_city_id        UUID,
    source             VARCHAR(30)      NOT NULL DEFAULT 'ARTIST_PROFILE',
    status             VARCHAR(20)      NOT NULL DEFAULT 'ACTIVE',
    withdrawn_at       TIMESTAMPTZ,
    reactivation_count INTEGER          NOT NULL DEFAULT 0,
    first_raised_at    TIMESTAMPTZ      NOT NULL,
    raised_at          TIMESTAMPTZ      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version            BIGINT           NOT NULL DEFAULT 0,
    created_at         TIMESTAMPTZ      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMPTZ,

    CONSTRAINT pk_artist_demand_signals PRIMARY KEY (id),
    CONSTRAINT uq_artist_demand_signals_artist_user UNIQUE (artist_id, user_id),
    CONSTRAINT fk_artist_demand_signals_geo_city FOREIGN KEY (geo_city_id) REFERENCES geo_cities (id),
    CONSTRAINT fk_artist_demand_signals_artist FOREIGN KEY (artist_id) REFERENCES artists (id) ON DELETE CASCADE,
    CONSTRAINT fk_artist_demand_signals_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT ck_artist_demand_signals_source CHECK (source IN (
        'ARTIST_PROFILE', 'DISCOVERY_LIST', 'HEATMAP', 'SHARED_LINK', 'UNKNOWN')),
    CONSTRAINT ck_artist_demand_signals_status CHECK (status IN ('ACTIVE', 'WITHDRAWN')),
    CONSTRAINT ck_artist_demand_signals_reactivation_count CHECK (reactivation_count >= 0)
);

CREATE INDEX idx_artist_demand_signals_artist_city_slug_status ON artist_demand_signals (artist_id, city_slug, status);
CREATE INDEX idx_artist_demand_signals_artist_status_first_raised_at ON artist_demand_signals (artist_id, status, first_raised_at);
CREATE INDEX idx_artist_demand_signals_city_active ON artist_demand_signals (city_slug, artist_id) WHERE status = 'ACTIVE';
CREATE INDEX idx_artist_demand_signals_created_at ON artist_demand_signals (created_at);
CREATE INDEX idx_artist_demand_signals_user_raised_at ON artist_demand_signals (user_id, raised_at);
CREATE INDEX idx_artist_demand_signals_user_created_at ON artist_demand_signals (user_id, created_at);
CREATE INDEX idx_artist_demand_signals_geo_city ON artist_demand_signals (geo_city_id) WHERE geo_city_id IS NOT NULL;

COMMENT ON TABLE artist_demand_signals IS 'Bring Them: fans que piden a un artista en su ciudad. Uno por fan y artista.';

CREATE TABLE artist_city_demand_thresholds (
    id                       UUID         NOT NULL,
    artist_id                UUID         NOT NULL,
    city_slug                VARCHAR(150) NOT NULL,
    threshold                INTEGER      NOT NULL,
    active_count_at_crossing BIGINT       NOT NULL,
    reached_at               TIMESTAMPTZ  NOT NULL,

    CONSTRAINT pk_artist_city_demand_thresholds PRIMARY KEY (id),
    CONSTRAINT uq_artist_city_demand_thresholds_artist_city_slug_threshold UNIQUE (artist_id, city_slug, threshold),
    CONSTRAINT fk_artist_city_demand_thresholds_artist FOREIGN KEY (artist_id) REFERENCES artists (id) ON DELETE CASCADE,
    CONSTRAINT ck_artist_city_demand_thresholds_threshold CHECK (threshold >= 0),
    CONSTRAINT ck_artist_city_demand_thresholds_active_count_at_crossing CHECK (active_count_at_crossing >= 0)
);

COMMENT ON TABLE artist_city_demand_thresholds IS 'Umbrales de peticiones que ya ha superado un artista en una ciudad.';

-- ── ADN musical (musicdna) ──────────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE user_music_dna (
    id                 UUID          NOT NULL,
    user_id            UUID          NOT NULL,
    intensidad_score   NUMERIC(4, 2) NOT NULL,
    intensidad_label   VARCHAR(30)   NOT NULL,
    diversidad_score   NUMERIC(4, 2) NOT NULL,
    diversidad_label   VARCHAR(30)   NOT NULL,
    criticidad_score   NUMERIC(4, 2) NOT NULL,
    criticidad_label   VARCHAR(30)   NOT NULL,
    localismo_score    NUMERIC(4, 2) NOT NULL,
    localismo_label    VARCHAR(30)   NOT NULL,
    antiguedad_score   NUMERIC(4, 2) NOT NULL,
    antiguedad_label   VARCHAR(30)   NOT NULL,
    autenticidad_score NUMERIC(4, 2) NOT NULL,
    autenticidad_label VARCHAR(30)   NOT NULL,
    summary_phrase     VARCHAR(200)  NOT NULL,
    calculated_at      TIMESTAMPTZ   NOT NULL,
    data_sufficiency   VARCHAR(20)   NOT NULL DEFAULT 'ESTABLISHED',
    version            BIGINT        NOT NULL DEFAULT 0,

    CONSTRAINT pk_user_music_dna PRIMARY KEY (id),
    CONSTRAINT uq_user_music_dna_user_id UNIQUE (user_id),
    CONSTRAINT fk_user_music_dna_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT ck_user_music_dna_data_sufficiency CHECK (data_sufficiency IN (
        'INSUFFICIENT', 'EMERGING', 'ESTABLISHED')),
    CONSTRAINT ck_user_music_dna_intensidad_score CHECK (intensidad_score BETWEEN 0 AND 10),
    CONSTRAINT ck_user_music_dna_diversidad_score CHECK (diversidad_score BETWEEN 0 AND 10),
    CONSTRAINT ck_user_music_dna_criticidad_score CHECK (criticidad_score BETWEEN 0 AND 10),
    CONSTRAINT ck_user_music_dna_localismo_score CHECK (localismo_score BETWEEN 0 AND 10),
    CONSTRAINT ck_user_music_dna_antiguedad_score CHECK (antiguedad_score BETWEEN 0 AND 10),
    CONSTRAINT ck_user_music_dna_autenticidad_score CHECK (autenticidad_score BETWEEN 0 AND 10)
);

COMMENT ON TABLE user_music_dna IS 'ADN musical actual de un fan: seis dimensiones de 0 a 10.';

CREATE TABLE user_music_dna_history (
    id                 UUID          NOT NULL,
    user_id            UUID          NOT NULL,
    intensidad_score   NUMERIC(4, 2) NOT NULL,
    intensidad_label   VARCHAR(30)   NOT NULL,
    diversidad_score   NUMERIC(4, 2) NOT NULL,
    diversidad_label   VARCHAR(30)   NOT NULL,
    criticidad_score   NUMERIC(4, 2) NOT NULL,
    criticidad_label   VARCHAR(30)   NOT NULL,
    localismo_score    NUMERIC(4, 2) NOT NULL,
    localismo_label    VARCHAR(30)   NOT NULL,
    antiguedad_score   NUMERIC(4, 2) NOT NULL,
    antiguedad_label   VARCHAR(30)   NOT NULL,
    autenticidad_score NUMERIC(4, 2) NOT NULL,
    autenticidad_label VARCHAR(30)   NOT NULL,
    data_sufficiency   VARCHAR(20)   NOT NULL,
    summary_phrase     VARCHAR(200)  NOT NULL,
    calculated_at      TIMESTAMPTZ   NOT NULL,

    CONSTRAINT pk_user_music_dna_history PRIMARY KEY (id),
    CONSTRAINT fk_user_music_dna_history_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT ck_user_music_dna_history_data_sufficiency CHECK (data_sufficiency IN (
        'INSUFFICIENT', 'EMERGING', 'ESTABLISHED')),
    CONSTRAINT ck_user_music_dna_history_intensidad_score CHECK (intensidad_score BETWEEN 0 AND 10),
    CONSTRAINT ck_user_music_dna_history_diversidad_score CHECK (diversidad_score BETWEEN 0 AND 10),
    CONSTRAINT ck_user_music_dna_history_criticidad_score CHECK (criticidad_score BETWEEN 0 AND 10),
    CONSTRAINT ck_user_music_dna_history_localismo_score CHECK (localismo_score BETWEEN 0 AND 10),
    CONSTRAINT ck_user_music_dna_history_antiguedad_score CHECK (antiguedad_score BETWEEN 0 AND 10),
    CONSTRAINT ck_user_music_dna_history_autenticidad_score CHECK (autenticidad_score BETWEEN 0 AND 10)
);

CREATE INDEX idx_user_music_dna_history_user_calculated ON user_music_dna_history (user_id, calculated_at DESC);

COMMENT ON TABLE user_music_dna_history IS 'ADN musical anterior de un fan. Solo se añaden filas.';

CREATE TABLE music_dna_card (
    id                       UUID         NOT NULL,
    user_id                  UUID         NOT NULL,
    share_token              VARCHAR(64)  NOT NULL,
    image_asset_id           VARCHAR(255) NOT NULL,
    summary_phrase           VARCHAR(200) NOT NULL,
    source_dna_calculated_at TIMESTAMPTZ  NOT NULL,
    created_at               TIMESTAMPTZ  NOT NULL,

    CONSTRAINT pk_music_dna_card PRIMARY KEY (id),
    CONSTRAINT uq_music_dna_card_share_token UNIQUE (share_token),
    CONSTRAINT fk_music_dna_card_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX idx_music_dna_card_user_id ON music_dna_card (user_id);

COMMENT ON TABLE music_dna_card IS 'Cartas del ADN musical para compartir.';

CREATE TABLE music_dna_card_share_event (
    id        UUID        NOT NULL,
    card_id   UUID        NOT NULL,
    channel   VARCHAR(50) NOT NULL,
    shared_at TIMESTAMPTZ NOT NULL,
    shared_on DATE,

    CONSTRAINT pk_music_dna_card_share_event PRIMARY KEY (id),
    CONSTRAINT uq_music_dna_card_share_event_card_channel_shared_on UNIQUE (card_id, channel, shared_on),
    CONSTRAINT fk_music_dna_card_share_event_card FOREIGN KEY (card_id) REFERENCES music_dna_card (id) ON DELETE CASCADE,
    CONSTRAINT ck_music_dna_card_share_event_channel CHECK (channel IN (
        'instagram_stories', 'whatsapp', 'native_share', 'generic'))
);

COMMENT ON TABLE music_dna_card_share_event IS 'Veces que se comparte una carta; cuenta una por canal y día.';
