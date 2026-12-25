-- Conciertos a la venta, entradas, reseñas y setlists.

-- ── Conciertos (event) ──────────────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE events (
    id                          UUID             NOT NULL,
    title                       VARCHAR(255)     NOT NULL,
    promoter_id                 UUID             NOT NULL,
    status                      VARCHAR(20)      NOT NULL DEFAULT 'DRAFT',
    amount                      NUMERIC(10, 2),
    currency                    VARCHAR(10),
    discounted_amount           NUMERIC(10, 2),
    total_capacity              INTEGER,
    available_capacity          INTEGER,
    event_date                  TIMESTAMPTZ,
    reveal_at                   TIMESTAMPTZ,
    venue_street_snapshot       VARCHAR(255),
    venue_city_snapshot         VARCHAR(100),
    venue_country_snapshot      VARCHAR(100),
    venue_name_snapshot         VARCHAR(255),
    venue_latitude_snapshot     DOUBLE PRECISION,
    venue_longitude_snapshot    DOUBLE PRECISION,
    cover_image_asset_id        VARCHAR(512),
    flash_deal_enabled          BOOLEAN          NOT NULL DEFAULT FALSE,
    flash_deal_hours_threshold  INTEGER,
    flash_deal_discount_percent INTEGER,
    flash_deal_applied          BOOLEAN          NOT NULL DEFAULT FALSE,
    review_count                INTEGER          NOT NULL DEFAULT 0,
    avg_overall_rating          DOUBLE PRECISION NOT NULL DEFAULT 0.00,
    avg_artist_rating           DOUBLE PRECISION NOT NULL DEFAULT 0.00,
    avg_sound_rating            DOUBLE PRECISION NOT NULL DEFAULT 0.00,
    avg_ambience_rating         DOUBLE PRECISION NOT NULL DEFAULT 0.00,
    avg_venue_rating            DOUBLE PRECISION NOT NULL DEFAULT 0.00,
    avg_setlist_rating          DOUBLE PRECISION NOT NULL DEFAULT 0.00,
    description                 TEXT,
    venue_id                    UUID,
    flash_deal_price            NUMERIC(10, 2),
    flash_deal_duration_hours   INTEGER,
    flash_deal_ends_at          TIMESTAMPTZ,
    version                     BIGINT           NOT NULL DEFAULT 0,
    created_at                  TIMESTAMPTZ      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at                  TIMESTAMPTZ      NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_events PRIMARY KEY (id),
    CONSTRAINT fk_events_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE RESTRICT,
    CONSTRAINT ck_events_status CHECK (status IN ('DRAFT', 'PUBLISHED', 'SOLD_OUT', 'FINISHED', 'CANCELLED')),
    CONSTRAINT ck_events_available_capacity CHECK (available_capacity BETWEEN 0 AND total_capacity),
    CONSTRAINT ck_events_flash_deal_discount_percent CHECK (flash_deal_discount_percent BETWEEN 0 AND 100),
    CONSTRAINT ck_events_avg_overall_rating CHECK (avg_overall_rating BETWEEN 0 AND 5),
    CONSTRAINT ck_events_avg_artist_rating CHECK (avg_artist_rating BETWEEN 0 AND 5),
    CONSTRAINT ck_events_avg_sound_rating CHECK (avg_sound_rating BETWEEN 0 AND 5),
    CONSTRAINT ck_events_avg_ambience_rating CHECK (avg_ambience_rating BETWEEN 0 AND 5),
    CONSTRAINT ck_events_avg_venue_rating CHECK (avg_venue_rating BETWEEN 0 AND 5),
    CONSTRAINT ck_events_avg_setlist_rating CHECK (avg_setlist_rating BETWEEN 0 AND 5),
    CONSTRAINT ck_events_amount CHECK (amount >= 0),
    CONSTRAINT ck_events_discounted_amount CHECK (discounted_amount >= 0),
    CONSTRAINT ck_events_total_capacity CHECK (total_capacity >= 0),
    CONSTRAINT ck_events_review_count CHECK (review_count >= 0),
    CONSTRAINT ck_events_flash_deal_price CHECK (flash_deal_price >= 0),
    CONSTRAINT ck_events_flash_deal_hours_threshold CHECK (flash_deal_hours_threshold >= 0),
    CONSTRAINT ck_events_flash_deal_duration_hours CHECK (flash_deal_duration_hours >= 0)
);

CREATE INDEX idx_events_city_date ON events (venue_city_snapshot, event_date);
CREATE INDEX idx_events_discount_ends_at ON events (flash_deal_ends_at) WHERE flash_deal_applied AND flash_deal_ends_at IS NOT NULL;
CREATE INDEX idx_events_event_date ON events (event_date);
CREATE INDEX idx_events_flash_deal_candidates ON events (event_date, flash_deal_hours_threshold) WHERE status = 'PUBLISHED' AND flash_deal_enabled AND NOT flash_deal_applied;
CREATE INDEX idx_events_geo_published ON events (venue_latitude_snapshot, venue_longitude_snapshot) WHERE status = 'PUBLISHED' AND venue_latitude_snapshot IS NOT NULL AND venue_longitude_snapshot IS NOT NULL;
CREATE INDEX idx_events_promoter_date ON events (promoter_id, event_date);
CREATE INDEX idx_events_status ON events (status);
CREATE INDEX idx_events_venue_id ON events (venue_id);
CREATE INDEX idx_events_venue_normalized ON events (lower(TRIM(venue_name_snapshot)));

COMMENT ON TABLE events IS 'Conciertos a la venta. La sala va copiada para que un cambio en su ficha no altere los ya publicados.';

CREATE TABLE event_genres (
    event_id UUID        NOT NULL,
    genre    VARCHAR(20) NOT NULL,

    CONSTRAINT pk_event_genres PRIMARY KEY (event_id, genre),
    CONSTRAINT fk_event_genres_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE,
    CONSTRAINT ck_event_genres_genre CHECK (genre IN (
        'ROCK', 'POP', 'TECHNO', 'REGGAETON', 'HIP_HOP', 'HOUSE', 'INDIE', 'METAL', 'TRAP', 'JAZZ', 'CLASSICAL',
        'FLAMENCO', 'R_AND_B', 'PUNK', 'LATIN_JAZZ', 'ELECTRONIC', 'SURPRISE'))
);

CREATE INDEX idx_event_genres_genre ON event_genres (genre);

COMMENT ON TABLE event_genres IS 'Géneros de un concierto.';

CREATE TABLE event_artists (
    event_id  UUID    NOT NULL,
    position  INTEGER NOT NULL,
    artist_id UUID    NOT NULL,

    CONSTRAINT pk_event_artists PRIMARY KEY (event_id, position),
    CONSTRAINT fk_event_artists_artist FOREIGN KEY (artist_id) REFERENCES artists (id) ON DELETE CASCADE,
    CONSTRAINT fk_event_artists_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE
);

CREATE INDEX idx_event_artists_artist_id ON event_artists (artist_id);

COMMENT ON TABLE event_artists IS 'Cartel de un concierto; la posición 0 es el cabeza de cartel.';

-- ── Entradas (ticket) ───────────────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE tickets (
    id           UUID           NOT NULL,
    user_id      UUID           NOT NULL,
    event_id     UUID           NOT NULL,
    qr_code      VARCHAR(512),
    status       VARCHAR(20)    NOT NULL DEFAULT 'PURCHASED',
    purchased_at TIMESTAMPTZ    NOT NULL,
    used_at      TIMESTAMPTZ,
    price_paid   NUMERIC(10, 2),
    version      BIGINT         NOT NULL DEFAULT 0,

    CONSTRAINT pk_tickets PRIMARY KEY (id),
    CONSTRAINT uq_tickets_qr UNIQUE (qr_code),
    CONSTRAINT fk_tickets_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE RESTRICT,
    CONSTRAINT fk_tickets_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT ck_tickets_status CHECK (status IN ('PENDING_PAYMENT', 'PURCHASED', 'USED', 'CANCELLED')),
    CONSTRAINT ck_tickets_qr_when_sold CHECK (qr_code IS NOT NULL OR status IN ('PENDING_PAYMENT', 'CANCELLED')),
    CONSTRAINT ck_tickets_price_paid CHECK (price_paid >= 0)
);

CREATE INDEX idx_tickets_event_id ON tickets (event_id);
CREATE INDEX idx_tickets_event_used_at ON tickets (event_id, used_at) WHERE used_at IS NOT NULL;
CREATE INDEX idx_tickets_pending_payment ON tickets (purchased_at) WHERE status = 'PENDING_PAYMENT';
CREATE INDEX idx_tickets_status ON tickets (status);
CREATE INDEX idx_tickets_user_id ON tickets (user_id);
CREATE UNIQUE INDEX uq_tickets_user_event ON tickets (user_id, event_id) WHERE status <> 'CANCELLED';

COMMENT ON TABLE tickets IS 'Entradas. Una por persona y concierto, salvo las canceladas.';

-- ── Reseñas (review) ────────────────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE reviews (
    id                      UUID         NOT NULL,
    user_id                 UUID         NOT NULL,
    event_id                UUID         NOT NULL,
    ticket_id               UUID         NOT NULL,
    artist_rating           INTEGER      NOT NULL,
    sound_rating            INTEGER      NOT NULL,
    ambience_rating         INTEGER      NOT NULL,
    venue_rating            INTEGER      NOT NULL,
    setlist_rating          INTEGER      NOT NULL,
    overall_rating          INTEGER      NOT NULL,
    comment                 VARCHAR(300),
    photo_url               VARCHAR(512),
    points_awarded          INTEGER      NOT NULL DEFAULT 50,
    status                  VARCHAR(20)  NOT NULL DEFAULT 'PUBLISHED',
    attendance_verification VARCHAR(20)  NOT NULL DEFAULT 'UNVERIFIED',
    custom_attributes       JSONB        NOT NULL DEFAULT '{}',
    version                 BIGINT       NOT NULL DEFAULT 0,
    created_at              TIMESTAMPTZ  NOT NULL,
    updated_at              TIMESTAMPTZ  NOT NULL,

    CONSTRAINT pk_reviews PRIMARY KEY (id),
    CONSTRAINT uq_reviews_ticket UNIQUE (ticket_id),
    CONSTRAINT fk_reviews_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE RESTRICT,
    CONSTRAINT fk_reviews_ticket FOREIGN KEY (ticket_id) REFERENCES tickets (id) ON DELETE RESTRICT,
    CONSTRAINT fk_reviews_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT ck_reviews_status CHECK (status IN ('PUBLISHED', 'HIDDEN')),
    CONSTRAINT ck_reviews_attendance_verification CHECK (attendance_verification IN ('TICKET_VERIFIED', 'UNVERIFIED')),
    CONSTRAINT ck_reviews_artist_rating CHECK (artist_rating BETWEEN 1 AND 5),
    CONSTRAINT ck_reviews_sound_rating CHECK (sound_rating BETWEEN 1 AND 5),
    CONSTRAINT ck_reviews_ambience_rating CHECK (ambience_rating BETWEEN 1 AND 5),
    CONSTRAINT ck_reviews_venue_rating CHECK (venue_rating BETWEEN 1 AND 5),
    CONSTRAINT ck_reviews_setlist_rating CHECK (setlist_rating BETWEEN 1 AND 5),
    CONSTRAINT ck_reviews_overall_rating CHECK (overall_rating BETWEEN 1 AND 5),
    CONSTRAINT ck_reviews_points_awarded CHECK (points_awarded >= 0)
);

CREATE INDEX idx_reviews_created_at ON reviews (created_at);
CREATE INDEX idx_reviews_event_created ON reviews (event_id, created_at DESC);
CREATE INDEX idx_reviews_status ON reviews (status);
CREATE INDEX idx_reviews_user_created ON reviews (user_id, created_at DESC);

COMMENT ON TABLE reviews IS 'Reseñas de conciertos; una por entrada.';

CREATE TABLE review_likes (
    review_id UUID NOT NULL,
    user_id   UUID NOT NULL,

    CONSTRAINT pk_review_likes PRIMARY KEY (review_id, user_id),
    CONSTRAINT fk_review_likes_review FOREIGN KEY (review_id) REFERENCES reviews (id) ON DELETE CASCADE,
    CONSTRAINT fk_review_likes_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX idx_review_likes_user_id ON review_likes (user_id);

COMMENT ON TABLE review_likes IS 'Quién ha marcado una reseña como útil.';

-- ── Setlists (setlist) ──────────────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE setlists (
    id         UUID        NOT NULL,
    event_id   UUID        NOT NULL,
    status     VARCHAR(10) NOT NULL DEFAULT 'DRAFT',
    version    BIGINT      NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT pk_setlists PRIMARY KEY (id),
    CONSTRAINT uq_setlists_event UNIQUE (event_id),
    CONSTRAINT fk_setlists_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE RESTRICT,
    CONSTRAINT ck_setlists_status CHECK (status IN ('DRAFT', 'CONFIRMED'))
);

COMMENT ON TABLE setlists IS 'Setlist de un concierto.';

CREATE TABLE setlist_songs (
    id               UUID         NOT NULL,
    setlist_id       UUID         NOT NULL,
    artist           VARCHAR(120) NOT NULL,
    track            VARCHAR(160) NOT NULL,
    spotify_track_id VARCHAR(64),
    proposed_by      UUID         NOT NULL,
    position         INTEGER      NOT NULL,
    version          BIGINT       NOT NULL DEFAULT 0,

    CONSTRAINT pk_setlist_songs PRIMARY KEY (id),
    CONSTRAINT fk_setlist_songs_setlist FOREIGN KEY (setlist_id) REFERENCES setlists (id) ON DELETE CASCADE,
    CONSTRAINT fk_setlist_songs_proposed_by FOREIGN KEY (proposed_by) REFERENCES users (id) ON DELETE RESTRICT
);

CREATE INDEX idx_setlist_songs_proposed_by ON setlist_songs (proposed_by);
CREATE INDEX idx_setlist_songs_setlist_id ON setlist_songs (setlist_id);

COMMENT ON TABLE setlist_songs IS 'Canciones propuestas para un setlist.';

CREATE TABLE setlist_song_upvotes (
    song_id UUID NOT NULL,
    user_id UUID NOT NULL,

    CONSTRAINT pk_setlist_song_upvotes PRIMARY KEY (song_id, user_id),
    CONSTRAINT fk_setlist_song_upvotes_song FOREIGN KEY (song_id) REFERENCES setlist_songs (id) ON DELETE CASCADE,
    CONSTRAINT fk_setlist_song_upvotes_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX idx_setlist_song_upvotes_user_id ON setlist_song_upvotes (user_id);

COMMENT ON TABLE setlist_song_upvotes IS 'Votos a una canción propuesta.';
