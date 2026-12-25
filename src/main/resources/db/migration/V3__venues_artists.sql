-- Catálogo: salas y artistas.

-- ── Salas (venue) ───────────────────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE venues (
    id                      UUID             NOT NULL,
    created_by_promoter_id  UUID,
    name                    VARCHAR(255)     NOT NULL,
    address_street          VARCHAR(255)     NOT NULL,
    address_city            VARCHAR(100)     NOT NULL,
    address_country         VARCHAR(100)     NOT NULL,
    capacity_configurations JSONB            NOT NULL DEFAULT '[]',
    curfew_hard_cutoff      TIME,
    curfew_max_decibels     INTEGER,
    curfew_restricted_days  JSONB,
    curfew_notes            TEXT,
    evac_document_asset_id  VARCHAR(512),
    evac_certified_capacity INTEGER,
    evac_last_reviewed_at   DATE,
    evac_reviewed_by        VARCHAR(255),
    licenses                JSONB            NOT NULL DEFAULT '[]',
    dock_access_height_m    NUMERIC(6, 2),
    dock_access_width_m     NUMERIC(6, 2),
    dock_max_vehicle_kg     NUMERIC(10, 2),
    dock_window_start       TIME,
    dock_window_end         TIME,
    dock_count              INTEGER,
    dock_notes              TEXT,
    active                  BOOLEAN          NOT NULL DEFAULT TRUE,
    latitude                DOUBLE PRECISION,
    longitude               DOUBLE PRECISION,
    external_place_id       VARCHAR(255),
    verification_status     VARCHAR(30)      NOT NULL DEFAULT 'PENDING_VERIFICATION',
    verified_at             TIMESTAMPTZ,
    verified_by             VARCHAR(255),
    version                 BIGINT           NOT NULL DEFAULT 0,
    created_at              TIMESTAMPTZ      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at              TIMESTAMPTZ      NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_venues PRIMARY KEY (id),
    CONSTRAINT fk_venues_created_by_promoter FOREIGN KEY (created_by_promoter_id) REFERENCES promoters (id) ON DELETE SET NULL,
    CONSTRAINT ck_venues_verification_status CHECK (verification_status IN ('PENDING_VERIFICATION', 'VERIFIED')),
    CONSTRAINT ck_venues_curfew_max_decibels CHECK (curfew_max_decibels >= 0),
    CONSTRAINT ck_venues_evac_certified_capacity CHECK (evac_certified_capacity >= 0),
    CONSTRAINT ck_venues_dock_access_height_m CHECK (dock_access_height_m >= 0),
    CONSTRAINT ck_venues_dock_access_width_m CHECK (dock_access_width_m >= 0),
    CONSTRAINT ck_venues_dock_max_vehicle_kg CHECK (dock_max_vehicle_kg >= 0),
    CONSTRAINT ck_venues_dock_count CHECK (dock_count >= 0)
);

CREATE INDEX idx_venues_verification_status ON venues (verification_status);
CREATE UNIQUE INDEX uq_venues_external_place_id ON venues (external_place_id) WHERE external_place_id IS NOT NULL;
CREATE INDEX idx_venues_created_by_promoter ON venues (created_by_promoter_id) WHERE created_by_promoter_id IS NOT NULL;

COMMENT ON TABLE venues IS 'Ficha técnica de cada sala: aforos, límites de ruido, evacuación, licencias y muelle de carga. La comparten todas las promotoras.';

CREATE TABLE promoter_venue_profiles (
    id             UUID         NOT NULL,
    promoter_id    UUID         NOT NULL,
    venue_id       UUID         NOT NULL,
    contact_name   VARCHAR(255),
    contact_phone  VARCHAR(50),
    contact_email  VARCHAR(255),
    internal_notes TEXT,
    tags           JSONB        NOT NULL DEFAULT '[]',
    version        BIGINT       NOT NULL DEFAULT 0,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_promoter_venue_profiles PRIMARY KEY (id),
    CONSTRAINT uq_promoter_venue_profiles_promoter_venue UNIQUE (promoter_id, venue_id),
    CONSTRAINT fk_promoter_venue_profiles_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE CASCADE,
    CONSTRAINT fk_promoter_venue_profiles_venue FOREIGN KEY (venue_id) REFERENCES venues (id) ON DELETE CASCADE
);

CREATE INDEX idx_promoter_venue_profiles_venue ON promoter_venue_profiles (venue_id);

COMMENT ON TABLE promoter_venue_profiles IS 'Lo que cada promotora anota de una sala: contacto, notas y etiquetas. Es privado.';

-- ── Ficha del artista (artist) ──────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE artists (
    id                UUID             NOT NULL,
    promoter_id       UUID             NOT NULL,
    name              VARCHAR(100)     NOT NULL,
    origin            VARCHAR(150)     NOT NULL,
    image_asset_id    VARCHAR(2048),
    bio               VARCHAR(600),
    status            VARCHAR(20)      NOT NULL DEFAULT 'AVAILABLE',
    fee               VARCHAR(100),
    followers         VARCHAR(50),
    contact           VARCHAR(255)     NOT NULL,
    instagram_url     VARCHAR(500),
    spotify_url       VARCHAR(500),
    spotify_artist_id VARCHAR(50),
    spotify_name      VARCHAR(200),
    spotify_image_url VARCHAR(500),
    events_played     INTEGER          NOT NULL DEFAULT 0,
    avg_rating        DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    fee_min           NUMERIC(12, 2),
    fee_max           NUMERIC(12, 2),
    version           BIGINT           NOT NULL DEFAULT 0,
    created_at        TIMESTAMPTZ      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMPTZ      NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_artists PRIMARY KEY (id),
    CONSTRAINT uq_artists_spotify_artist UNIQUE (spotify_artist_id),
    CONSTRAINT fk_artists_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE CASCADE,
    CONSTRAINT ck_artists_status CHECK (status IN ('AVAILABLE', 'NEGOTIATING', 'CONFIRMED', 'INACTIVE')),
    CONSTRAINT ck_artists_events_played CHECK (events_played >= 0),
    CONSTRAINT ck_artists_fee_range CHECK (fee_min IS NULL OR (fee_min >= 0 AND fee_max IS NOT NULL AND fee_max >= fee_min)),
    CONSTRAINT ck_artists_avg_rating CHECK (avg_rating BETWEEN 0 AND 5)
);

CREATE INDEX idx_artists_promoter_id ON artists (promoter_id);
CREATE INDEX idx_artists_status ON artists (status);

COMMENT ON TABLE artists IS 'Artistas que lleva cada promotora.';

CREATE TABLE artist_genres (
    artist_id UUID        NOT NULL,
    genre     VARCHAR(50) NOT NULL,

    CONSTRAINT pk_artist_genres PRIMARY KEY (artist_id, genre),
    CONSTRAINT fk_artist_genres_artist FOREIGN KEY (artist_id) REFERENCES artists (id) ON DELETE CASCADE,
    CONSTRAINT ck_artist_genres_genre CHECK (genre IN (
        'ROCK', 'POP', 'TECHNO', 'REGGAETON', 'HIP_HOP', 'HOUSE', 'INDIE', 'METAL', 'TRAP', 'JAZZ', 'CLASSICAL',
        'FLAMENCO', 'R_AND_B', 'PUNK', 'LATIN_JAZZ', 'ELECTRONIC', 'SURPRISE'))
);

CREATE INDEX idx_artist_genres_genre ON artist_genres (genre);

COMMENT ON TABLE artist_genres IS 'Géneros de un artista.';

CREATE TABLE artist_tags (
    artist_id UUID         NOT NULL,
    tag       VARCHAR(100) NOT NULL,

    CONSTRAINT pk_artist_tags PRIMARY KEY (artist_id, tag),
    CONSTRAINT fk_artist_tags_artist FOREIGN KEY (artist_id) REFERENCES artists (id) ON DELETE CASCADE
);

COMMENT ON TABLE artist_tags IS 'Etiquetas internas de la promotora.';

CREATE TABLE artist_spotify_genres (
    artist_id UUID         NOT NULL,
    genre     VARCHAR(100) NOT NULL,

    CONSTRAINT pk_artist_spotify_genres PRIMARY KEY (artist_id, genre),
    CONSTRAINT fk_artist_spotify_genres_artist FOREIGN KEY (artist_id) REFERENCES artists (id) ON DELETE CASCADE
);

COMMENT ON TABLE artist_spotify_genres IS 'Géneros que Spotify da a un artista.';

CREATE TABLE artist_explore_profile (
    artist_id   UUID         NOT NULL,
    visible     BOOLEAN      NOT NULL DEFAULT TRUE,
    city        VARCHAR(100),
    style_tags  VARCHAR(120),
    sounds_like VARCHAR(130),
    version     BIGINT       NOT NULL DEFAULT 0,
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_artist_explore_profile PRIMARY KEY (artist_id),
    CONSTRAINT fk_artist_explore_profile_artist FOREIGN KEY (artist_id) REFERENCES artists (id) ON DELETE CASCADE
);

COMMENT ON TABLE artist_explore_profile IS 'Cómo se presenta el artista en Explora: visibilidad, ciudad, estilo y parecidos.';

-- ── Métricas del artista (artist) ───────────────────────────────────────────────────────────────────────────────────

CREATE TABLE artist_metrics_snapshot (
    id                 UUID        NOT NULL,
    artist_id          UUID        NOT NULL,
    snapshot_date      DATE        NOT NULL,
    spotify_popularity INTEGER,
    spotify_followers  INTEGER,
    last_release_date  DATE,
    total_releases     INTEGER,
    created_at         TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_artist_metrics_snapshot PRIMARY KEY (id),
    CONSTRAINT uq_artist_metrics_snapshot_artist_snapshot_date UNIQUE (artist_id, snapshot_date),
    CONSTRAINT fk_artist_metrics_snapshot_artist FOREIGN KEY (artist_id) REFERENCES artists (id) ON DELETE CASCADE,
    CONSTRAINT ck_artist_metrics_snapshot_spotify_popularity CHECK (spotify_popularity >= 0),
    CONSTRAINT ck_artist_metrics_snapshot_spotify_followers CHECK (spotify_followers >= 0),
    CONSTRAINT ck_artist_metrics_snapshot_total_releases CHECK (total_releases >= 0)
);

CREATE INDEX idx_artist_metrics_snapshot_snapshot_date ON artist_metrics_snapshot (snapshot_date);

COMMENT ON TABLE artist_metrics_snapshot IS 'Foto diaria de las métricas de Spotify de un artista.';

CREATE TABLE artist_traction_snapshot (
    id                         UUID        NOT NULL,
    artist_id                  UUID        NOT NULL,
    snapshot_date              DATE        NOT NULL,
    bandsintown_followers      INTEGER,
    bandsintown_upcoming_shows INTEGER,
    created_at                 TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_artist_traction_snapshot PRIMARY KEY (id),
    CONSTRAINT uq_artist_traction_snapshot_artist_snapshot_date UNIQUE (artist_id, snapshot_date),
    CONSTRAINT fk_artist_traction_snapshot_artist FOREIGN KEY (artist_id) REFERENCES artists (id) ON DELETE CASCADE,
    CONSTRAINT ck_artist_traction_snapshot_bandsintown_followers CHECK (bandsintown_followers >= 0),
    CONSTRAINT ck_artist_traction_snapshot_bandsintown_upcoming_shows CHECK (bandsintown_upcoming_shows >= 0)
);

CREATE INDEX idx_artist_traction_snapshot_snapshot_date ON artist_traction_snapshot (snapshot_date);

COMMENT ON TABLE artist_traction_snapshot IS 'Foto diaria de los seguidores y próximos conciertos en Bandsintown.';

CREATE TABLE artist_traction_city_audience (
    snapshot_id    UUID         NOT NULL,
    city           VARCHAR(150) NOT NULL,
    country        VARCHAR(150) NOT NULL,
    audience_score INTEGER,
    source         VARCHAR(30)  NOT NULL,

    CONSTRAINT fk_artist_traction_city_audience_snapshot FOREIGN KEY (snapshot_id) REFERENCES artist_traction_snapshot (id) ON DELETE CASCADE,
    CONSTRAINT ck_artist_traction_city_audience_source CHECK (source IN (
        'SPOTIFY_FOR_ARTISTS', 'BANDSINTOWN', 'CHARTMETRIC', 'MANUAL'))
);

CREATE INDEX idx_artist_traction_city_audience_snapshot ON artist_traction_city_audience (snapshot_id);

COMMENT ON TABLE artist_traction_city_audience IS 'Audiencia por ciudad de una foto de tracción.';

-- ── Material de prensa (artist) ─────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE epk_asset (
    id          UUID         NOT NULL,
    artist_id   UUID         NOT NULL,
    promoter_id UUID         NOT NULL,
    type        VARCHAR(20)  NOT NULL,
    label       VARCHAR(150) NOT NULL,
    archived    BOOLEAN      NOT NULL DEFAULT FALSE,
    version     BIGINT       NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_epk_asset PRIMARY KEY (id),
    CONSTRAINT fk_epk_asset_artist FOREIGN KEY (artist_id) REFERENCES artists (id) ON DELETE CASCADE,
    CONSTRAINT fk_epk_asset_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE CASCADE,
    CONSTRAINT ck_epk_asset_type CHECK (type IN ('DOSSIER', 'LOGO_VECTOR', 'PRESS_PHOTO', 'RIDER'))
);

CREATE INDEX idx_epk_asset_artist_type ON epk_asset (artist_id, type);
CREATE INDEX idx_epk_asset_promoter_id ON epk_asset (promoter_id);

COMMENT ON TABLE epk_asset IS 'Material de prensa de un artista: dosier, logo, fotos y rider.';

CREATE TABLE epk_asset_version (
    epk_asset_id        UUID          NOT NULL,
    version_number      INTEGER       NOT NULL,
    stored_file         VARCHAR(2048) NOT NULL,
    file_name           VARCHAR(255)  NOT NULL,
    mime_type           VARCHAR(150)  NOT NULL,
    file_size_bytes     BIGINT        NOT NULL,
    uploaded_by_user_id VARCHAR(100)  NOT NULL,
    uploaded_at         TIMESTAMPTZ   NOT NULL,

    CONSTRAINT pk_epk_asset_version PRIMARY KEY (epk_asset_id, version_number),
    CONSTRAINT fk_epk_asset_version_epk_asset FOREIGN KEY (epk_asset_id) REFERENCES epk_asset (id) ON DELETE CASCADE,
    CONSTRAINT ck_epk_asset_version_file_size_bytes CHECK (file_size_bytes >= 0),
    CONSTRAINT ck_epk_asset_version_version_number CHECK (version_number >= 1)
);

COMMENT ON TABLE epk_asset_version IS 'Cada fichero subido de un material de prensa.';

CREATE TABLE epk_share_link (
    id                 UUID         NOT NULL,
    epk_asset_id       UUID         NOT NULL,
    version_number     INTEGER      NOT NULL,
    promoter_id        UUID         NOT NULL,
    token              VARCHAR(36)  NOT NULL,
    expires_at         TIMESTAMPTZ  NOT NULL,
    max_downloads      INTEGER,
    download_count     INTEGER      NOT NULL DEFAULT 0,
    revoked            BOOLEAN      NOT NULL DEFAULT FALSE,
    created_by_user_id VARCHAR(100) NOT NULL,
    version            BIGINT       NOT NULL DEFAULT 0,
    created_at         TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_epk_share_link PRIMARY KEY (id),
    CONSTRAINT uq_epk_share_link_token UNIQUE (token),
    CONSTRAINT fk_epk_share_link_epk_asset FOREIGN KEY (epk_asset_id) REFERENCES epk_asset (id) ON DELETE CASCADE,
    CONSTRAINT fk_epk_share_link_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE CASCADE,
    CONSTRAINT ck_epk_share_link_max_downloads CHECK (max_downloads > 0),
    CONSTRAINT ck_epk_share_link_version_number CHECK (version_number >= 1),
    CONSTRAINT ck_epk_share_link_download_count CHECK (download_count >= 0)
);

CREATE INDEX idx_epk_share_link_asset_id ON epk_share_link (epk_asset_id);
CREATE INDEX idx_epk_share_link_expired ON epk_share_link (expires_at) WHERE NOT revoked;
CREATE INDEX idx_epk_share_link_promoter ON epk_share_link (promoter_id);

COMMENT ON TABLE epk_share_link IS 'Enlaces públicos para descargar una versión, con caducidad y máximo de descargas.';

-- ── Equipo y formación (artist) ─────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE roster_member (
    id                 UUID         NOT NULL,
    artist_id          UUID         NOT NULL,
    promoter_id        UUID         NOT NULL,
    name               VARCHAR(100) NOT NULL,
    role               VARCHAR(20)  NOT NULL,
    phone              VARCHAR(30)  NOT NULL,
    email              VARCHAR(255),
    billing_legal_name VARCHAR(255),
    billing_tax_id     VARCHAR(255),
    billing_address    VARCHAR(255),
    billing_iban       VARCHAR(255),
    is_primary         BOOLEAN      NOT NULL DEFAULT FALSE,
    active             BOOLEAN      NOT NULL DEFAULT TRUE,
    version            BIGINT       NOT NULL DEFAULT 0,
    created_at         TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_roster_member PRIMARY KEY (id),
    CONSTRAINT fk_roster_member_artist FOREIGN KEY (artist_id) REFERENCES artists (id) ON DELETE CASCADE,
    CONSTRAINT fk_roster_member_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE CASCADE,
    CONSTRAINT ck_roster_member_role CHECK (role IN (
        'BOOKING_AGENT', 'MANAGEMENT', 'TOUR_MANAGER', 'PR', 'LEGAL', 'OTHER'))
);

CREATE INDEX idx_roster_member_artist_id ON roster_member (artist_id);
CREATE INDEX idx_roster_member_promoter_id ON roster_member (promoter_id);

COMMENT ON TABLE roster_member IS 'Equipo profesional de un artista: agente, management, prensa.';

CREATE TABLE band_member (
    id           UUID         NOT NULL,
    artist_id    UUID         NOT NULL,
    promoter_id  UUID         NOT NULL,
    name         VARCHAR(100) NOT NULL,
    role_in_band VARCHAR(100),
    active       BOOLEAN      NOT NULL DEFAULT TRUE,
    version      BIGINT       NOT NULL DEFAULT 0,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_band_member PRIMARY KEY (id),
    CONSTRAINT fk_band_member_artist FOREIGN KEY (artist_id) REFERENCES artists (id) ON DELETE CASCADE,
    CONSTRAINT fk_band_member_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE CASCADE
);

CREATE INDEX idx_band_member_active ON band_member (active) WHERE active;
CREATE INDEX idx_band_member_artist_id ON band_member (artist_id);
CREATE INDEX idx_band_member_promoter_id ON band_member (promoter_id);

COMMENT ON TABLE band_member IS 'Componentes de un grupo.';

CREATE TABLE band_member_document (
    band_member_id  UUID         NOT NULL,
    doc_type        VARCHAR(20)  NOT NULL,
    document_number VARCHAR(100) NOT NULL,
    issuing_country VARCHAR(100) NOT NULL,
    expiry_date     DATE,

    CONSTRAINT fk_band_member_document_band_member FOREIGN KEY (band_member_id) REFERENCES band_member (id) ON DELETE CASCADE,
    CONSTRAINT ck_band_member_document_doc_type CHECK (doc_type IN (
        'NATIONAL_ID', 'PASSPORT', 'WORK_VISA', 'RESIDENCE_PERMIT'))
);

CREATE INDEX idx_band_member_document_expiry_date ON band_member_document (expiry_date) WHERE expiry_date IS NOT NULL;
CREATE INDEX idx_band_member_document_band_member ON band_member_document (band_member_id);

COMMENT ON TABLE band_member_document IS 'Documentos de identidad y visados de un componente.';

CREATE TABLE document_expiry_alert (
    id             UUID        NOT NULL,
    promoter_id    UUID        NOT NULL,
    artist_id      UUID        NOT NULL,
    band_member_id UUID        NOT NULL,
    document_type  VARCHAR(20) NOT NULL,
    expiry_date    DATE        NOT NULL,
    message        TEXT        NOT NULL,
    read           BOOLEAN     NOT NULL DEFAULT FALSE,
    version        BIGINT      NOT NULL DEFAULT 0,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_document_expiry_alert PRIMARY KEY (id),
    CONSTRAINT uq_document_expiry_alert_document UNIQUE (band_member_id, document_type, expiry_date),
    CONSTRAINT fk_document_expiry_alert_artist FOREIGN KEY (artist_id) REFERENCES artists (id) ON DELETE CASCADE,
    CONSTRAINT fk_document_expiry_alert_band_member FOREIGN KEY (band_member_id) REFERENCES band_member (id) ON DELETE CASCADE,
    CONSTRAINT fk_document_expiry_alert_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE CASCADE,
    CONSTRAINT ck_document_expiry_alert_document_type CHECK (document_type IN (
        'NATIONAL_ID', 'PASSPORT', 'WORK_VISA', 'RESIDENCE_PERMIT'))
);

CREATE INDEX idx_document_expiry_alert_member_unread ON document_expiry_alert (band_member_id, document_type) WHERE NOT read;
CREATE INDEX idx_document_expiry_alert_promoter ON document_expiry_alert (promoter_id);
CREATE INDEX idx_document_expiry_alert_unread ON document_expiry_alert (promoter_id, created_at DESC) WHERE NOT read;
CREATE INDEX idx_document_expiry_alert_artist ON document_expiry_alert (artist_id);

COMMENT ON TABLE document_expiry_alert IS 'Avisos de documentos que caducan; uno por documento y fecha de caducidad.';
