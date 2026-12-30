-- Comunidad del fan: seguidores, diario, listas, creadores y pasaporte.

-- ── Seguidores y privacidad (social) ────────────────────────────────────────────────────────────────────────────────

CREATE TABLE user_follows (
    follower_id UUID        NOT NULL,
    followee_id UUID        NOT NULL,
    followed_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_user_follows PRIMARY KEY (follower_id, followee_id),
    CONSTRAINT fk_user_follows_followee FOREIGN KEY (followee_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_follows_follower FOREIGN KEY (follower_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT ck_user_follows_no_self CHECK (follower_id <> followee_id)
);

CREATE INDEX idx_user_follows_followee_latest ON user_follows (followee_id, followed_at DESC);
CREATE INDEX idx_user_follows_follower_latest ON user_follows (follower_id, followed_at DESC);

COMMENT ON TABLE user_follows IS 'Quién sigue a quién.';

CREATE TABLE follow_requests (
    id           UUID        NOT NULL,
    requester_id UUID        NOT NULL,
    target_id    UUID        NOT NULL,
    status       VARCHAR(20) NOT NULL,
    responded_at TIMESTAMPTZ,
    version      BIGINT      NOT NULL DEFAULT 0,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_follow_requests PRIMARY KEY (id),
    CONSTRAINT uq_follow_requests_requester_target UNIQUE (requester_id, target_id),
    CONSTRAINT fk_follow_requests_requester FOREIGN KEY (requester_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_follow_requests_target FOREIGN KEY (target_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT ck_follow_requests_status CHECK (status IN ('PENDING', 'ACCEPTED', 'REJECTED')),
    CONSTRAINT ck_follow_requests_no_self CHECK (requester_id <> target_id)
);

CREATE INDEX idx_follow_requests_pending_latest ON follow_requests (target_id, created_at DESC) WHERE status = 'PENDING';
CREATE INDEX idx_follow_requests_target ON follow_requests (target_id);

COMMENT ON TABLE follow_requests IS 'Peticiones para seguir a una cuenta privada.';

CREATE TABLE user_privacy_settings (
    user_id    UUID        NOT NULL,
    is_private BOOLEAN     NOT NULL DEFAULT FALSE,
    version    BIGINT      NOT NULL DEFAULT 0,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_user_privacy_settings PRIMARY KEY (user_id),
    CONSTRAINT fk_user_privacy_settings_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

COMMENT ON TABLE user_privacy_settings IS 'Privacidad de un fan. Sin fila, la cuenta es pública.';

-- ── Diario (journal) ────────────────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE journal_entries (
    id              UUID          NOT NULL,
    user_id         UUID          NOT NULL,
    artist_name     VARCHAR(150),
    artist_id       UUID,
    approx_date     DATE          NOT NULL,
    date_precision  VARCHAR(10)   NOT NULL,
    venue_name      VARCHAR(150),
    city            VARCHAR(100),
    event_id        UUID,
    notes           VARCHAR(1000),
    rating_criteria JSONB         NOT NULL DEFAULT '[]',
    genre           VARCHAR(30),
    visibility      VARCHAR(10)   NOT NULL DEFAULT 'PRIVATE',
    source          VARCHAR(20)   NOT NULL DEFAULT 'MANUAL',
    version         BIGINT        NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ   NOT NULL,
    updated_at      TIMESTAMPTZ   NOT NULL,

    CONSTRAINT pk_journal_entries PRIMARY KEY (id),
    CONSTRAINT fk_journal_entries_artist FOREIGN KEY (artist_id) REFERENCES artists (id) ON DELETE SET NULL,
    CONSTRAINT fk_journal_entries_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE SET NULL,
    CONSTRAINT fk_journal_entries_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT ck_journal_entries_date_precision CHECK (date_precision IN ('EXACT_DATE', 'MONTH', 'YEAR')),
    CONSTRAINT ck_journal_entries_genre CHECK (genre IN (
        'ROCK', 'POP', 'TECHNO', 'REGGAETON', 'HIP_HOP', 'HOUSE', 'INDIE', 'METAL', 'TRAP', 'JAZZ', 'CLASSICAL',
        'FLAMENCO', 'R_AND_B', 'PUNK', 'LATIN_JAZZ', 'ELECTRONIC', 'SURPRISE')),
    CONSTRAINT ck_journal_entries_visibility CHECK (visibility IN ('PRIVATE', 'PUBLIC')),
    CONSTRAINT ck_journal_entries_source CHECK (source IN ('MANUAL', 'BULK_IMPORT')),
    CONSTRAINT ck_journal_entries_artist_present CHECK (artist_name IS NOT NULL OR artist_id IS NOT NULL)
);

CREATE INDEX idx_journal_entries_artist_id ON journal_entries (artist_id);
CREATE INDEX idx_journal_entries_event_id ON journal_entries (event_id);
CREATE INDEX idx_journal_entries_user_date ON journal_entries (user_id, approx_date DESC, created_at DESC);
CREATE INDEX idx_journal_entries_user_latest ON journal_entries (user_id, created_at DESC);

COMMENT ON TABLE journal_entries IS 'Diario del fan: conciertos a los que fue, también anteriores a GresK.';

CREATE TABLE journal_entry_media (
    id               UUID         NOT NULL,
    entry_id         UUID         NOT NULL,
    media_type       VARCHAR(10)  NOT NULL,
    asset_id         VARCHAR(255) NOT NULL,
    display_order    INTEGER      NOT NULL DEFAULT 0,
    duration_seconds INTEGER,
    created_at       TIMESTAMPTZ  NOT NULL,

    CONSTRAINT pk_journal_entry_media PRIMARY KEY (id),
    CONSTRAINT fk_journal_entry_media_entry FOREIGN KEY (entry_id) REFERENCES journal_entries (id) ON DELETE CASCADE,
    CONSTRAINT ck_journal_entry_media_media_type CHECK (media_type IN ('PHOTO', 'VIDEO')),
    CONSTRAINT ck_journal_entry_media_video_has_duration CHECK (media_type = 'PHOTO' OR duration_seconds IS NOT NULL),
    CONSTRAINT ck_journal_entry_media_duration_seconds CHECK (duration_seconds BETWEEN 0 AND 15)
);

CREATE INDEX idx_journal_entry_media_entry_id ON journal_entry_media (entry_id);

COMMENT ON TABLE journal_entry_media IS 'Fotos y vídeos de una entrada del diario.';

CREATE TABLE journal_entry_reports (
    id          UUID        NOT NULL,
    entry_id    UUID        NOT NULL,
    reporter_id UUID        NOT NULL,
    status      VARCHAR(10) NOT NULL DEFAULT 'PENDING',
    resolved_at TIMESTAMPTZ,
    resolved_by UUID,
    version     BIGINT      NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ NOT NULL,

    CONSTRAINT pk_journal_entry_reports PRIMARY KEY (id),
    CONSTRAINT uq_journal_entry_reports_entry_reporter UNIQUE (entry_id, reporter_id),
    CONSTRAINT fk_journal_entry_reports_entry FOREIGN KEY (entry_id) REFERENCES journal_entries (id) ON DELETE CASCADE,
    CONSTRAINT fk_journal_entry_reports_reporter FOREIGN KEY (reporter_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT ck_journal_entry_reports_status CHECK (status IN ('PENDING', 'REMOVED', 'DISMISSED'))
);

CREATE INDEX idx_journal_entry_reports_pending ON journal_entry_reports (entry_id, created_at) WHERE status = 'PENDING';
CREATE INDEX idx_journal_entry_reports_reporter ON journal_entry_reports (reporter_id);

COMMENT ON TABLE journal_entry_reports IS 'Denuncias de entradas del diario; una por persona y entrada.';

-- ── Listas (curation) ───────────────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE curated_lists (
    id          UUID         NOT NULL,
    owner_id    UUID         NOT NULL,
    title       VARCHAR(120) NOT NULL,
    description VARCHAR(500),
    visibility  VARCHAR(10)  NOT NULL DEFAULT 'PRIVATE',
    version     BIGINT       NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ  NOT NULL,
    updated_at  TIMESTAMPTZ  NOT NULL,

    CONSTRAINT pk_curated_lists PRIMARY KEY (id),
    CONSTRAINT fk_curated_lists_owner FOREIGN KEY (owner_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT ck_curated_lists_visibility CHECK (visibility IN ('PRIVATE', 'PUBLIC'))
);

CREATE INDEX idx_curated_lists_owner_latest ON curated_lists (owner_id, created_at DESC);
CREATE INDEX idx_curated_lists_public_latest ON curated_lists (created_at DESC) WHERE visibility = 'PUBLIC';

COMMENT ON TABLE curated_lists IS 'Listas de reseñas y entradas del diario que crea un fan.';

CREATE TABLE curated_list_items (
    id         UUID        NOT NULL,
    list_id    UUID        NOT NULL,
    entry_type VARCHAR(20) NOT NULL,
    entry_id   UUID        NOT NULL,
    position   INTEGER     NOT NULL,
    added_at   TIMESTAMPTZ NOT NULL,

    CONSTRAINT pk_curated_list_items PRIMARY KEY (id),
    CONSTRAINT uq_curated_list_items_entry UNIQUE (list_id, entry_type, entry_id),
    CONSTRAINT uq_curated_list_items_pos UNIQUE (list_id, position) DEFERRABLE INITIALLY DEFERRED,
    CONSTRAINT fk_curated_list_items_list FOREIGN KEY (list_id) REFERENCES curated_lists (id) ON DELETE CASCADE,
    CONSTRAINT ck_curated_list_items_entry_type CHECK (entry_type IN ('VERIFIED_REVIEW', 'JOURNAL_ENTRY'))
);

COMMENT ON TABLE curated_list_items IS 'Elementos de una lista, en orden. entry_type dice a qué tabla apunta entry_id.';

CREATE TABLE list_followers (
    list_id     UUID        NOT NULL,
    user_id     UUID        NOT NULL,
    followed_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT pk_list_followers PRIMARY KEY (list_id, user_id),
    CONSTRAINT fk_list_followers_list FOREIGN KEY (list_id) REFERENCES curated_lists (id) ON DELETE CASCADE,
    CONSTRAINT fk_list_followers_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX idx_list_followers_list_latest ON list_followers (list_id, followed_at DESC);
CREATE INDEX idx_list_followers_user_latest ON list_followers (user_id, followed_at DESC);

COMMENT ON TABLE list_followers IS 'Quién sigue una lista.';

-- ── Creadores (tastemaker) ──────────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE tastemaker_profiles (
    id           UUID          NOT NULL,
    account_id   UUID          NOT NULL,
    type         VARCHAR(20)   NOT NULL,
    display_name VARCHAR(150)  NOT NULL,
    bio          VARCHAR(1000),
    status       VARCHAR(20)   NOT NULL DEFAULT 'VERIFIED',
    verified_at  TIMESTAMPTZ,
    version      BIGINT        NOT NULL DEFAULT 0,
    created_at   TIMESTAMPTZ   NOT NULL,
    updated_at   TIMESTAMPTZ   NOT NULL,

    CONSTRAINT pk_tastemaker_profiles PRIMARY KEY (id),
    CONSTRAINT uq_tastemaker_profiles_account UNIQUE (account_id),
    CONSTRAINT fk_tastemaker_profiles_account FOREIGN KEY (account_id) REFERENCES accounts (id) ON DELETE RESTRICT,
    CONSTRAINT ck_tastemaker_profiles_type CHECK (type IN (
        'PROMOTER', 'LABEL', 'JOURNALIST', 'LOCAL_ARTIST', 'MEDIA_OUTLET')),
    CONSTRAINT ck_tastemaker_profiles_status CHECK (status IN ('VERIFIED', 'REVOKED'))
);

CREATE INDEX idx_tastemaker_profiles_status ON tastemaker_profiles (status);

COMMENT ON TABLE tastemaker_profiles IS 'Creadores verificados que pueden recomendar.';

CREATE TABLE tastemaker_followers (
    tastemaker_id UUID        NOT NULL,
    user_id       UUID        NOT NULL,
    followed_at   TIMESTAMPTZ NOT NULL,

    CONSTRAINT pk_tastemaker_followers PRIMARY KEY (tastemaker_id, user_id),
    CONSTRAINT fk_tastemaker_followers_tastemaker FOREIGN KEY (tastemaker_id) REFERENCES tastemaker_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_tastemaker_followers_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX idx_tastemaker_followers_tastemaker_latest ON tastemaker_followers (tastemaker_id, followed_at DESC);
CREATE INDEX idx_tastemaker_followers_user_latest ON tastemaker_followers (user_id, followed_at DESC);

COMMENT ON TABLE tastemaker_followers IS 'Quién sigue a un creador.';

CREATE TABLE recommendations (
    id                   UUID          NOT NULL,
    tastemaker_id        UUID          NOT NULL,
    target_type          VARCHAR(20)   NOT NULL,
    target_id            UUID          NOT NULL,
    note                 VARCHAR(1000),
    sponsored            BOOLEAN       NOT NULL DEFAULT FALSE,
    sponsor_name         VARCHAR(150),
    status               VARCHAR(20)   NOT NULL DEFAULT 'DRAFT',
    conflict_of_interest BOOLEAN       NOT NULL DEFAULT FALSE,
    published_at         TIMESTAMPTZ,
    retracted_at         TIMESTAMPTZ,
    version              BIGINT        NOT NULL DEFAULT 0,
    created_at           TIMESTAMPTZ   NOT NULL,
    updated_at           TIMESTAMPTZ   NOT NULL,

    CONSTRAINT pk_recommendations PRIMARY KEY (id),
    CONSTRAINT fk_recommendations_tastemaker FOREIGN KEY (tastemaker_id) REFERENCES tastemaker_profiles (id) ON DELETE CASCADE,
    CONSTRAINT ck_recommendations_target_type CHECK (target_type IN ('EVENT', 'ARTIST', 'VENUE', 'CURATED_LIST')),
    CONSTRAINT ck_recommendations_status CHECK (status IN ('DRAFT', 'PUBLISHED', 'RETRACTED')),
    CONSTRAINT ck_recommendations_sponsorship CHECK (sponsored = (sponsor_name IS NOT NULL))
);

CREATE INDEX idx_recommendations_target ON recommendations (target_type, target_id);
CREATE INDEX idx_recommendations_tastemaker_latest ON recommendations (tastemaker_id, created_at DESC);
CREATE INDEX idx_recommendations_tastemaker_status ON recommendations (tastemaker_id, status, published_at DESC);

COMMENT ON TABLE recommendations IS 'Recomendaciones de un creador. target_type dice a qué tabla apunta target_id.';

CREATE TABLE recommendation_attributions (
    id                UUID        NOT NULL,
    recommendation_id UUID        NOT NULL,
    tastemaker_id     UUID        NOT NULL,
    ticket_id         UUID        NOT NULL,
    user_id           UUID        NOT NULL,
    event_id          UUID        NOT NULL,
    attributed_at     TIMESTAMPTZ NOT NULL,

    CONSTRAINT pk_recommendation_attributions PRIMARY KEY (id),
    CONSTRAINT uq_recommendation_attributions_ticket UNIQUE (ticket_id),
    CONSTRAINT fk_recommendation_attributions_recommendation FOREIGN KEY (recommendation_id) REFERENCES recommendations (id) ON DELETE CASCADE
);

CREATE INDEX idx_recommendation_attributions_tastemaker ON recommendation_attributions (tastemaker_id);
CREATE INDEX idx_recommendation_attributions_recommendation ON recommendation_attributions (recommendation_id);

COMMENT ON TABLE recommendation_attributions IS 'Entradas compradas gracias a una recomendación.';

-- ── Pasaporte (passport) ────────────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE digital_passports (
    user_id       UUID        NOT NULL,
    current_level VARCHAR(20) NOT NULL DEFAULT 'BRONZE',
    version       BIGINT      NOT NULL DEFAULT 0,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_digital_passports PRIMARY KEY (user_id),
    CONSTRAINT ck_digital_passports_current_level CHECK (current_level IN ('BRONZE', 'SILVER', 'GOLD', 'PLATINUM'))
);

COMMENT ON TABLE digital_passports IS 'Pasaporte de un fan y su nivel.';

CREATE TABLE passport_stamps (
    id                      UUID         NOT NULL,
    user_id                 UUID         NOT NULL,
    ticket_id               UUID         NOT NULL,
    event_id                UUID         NOT NULL,
    venue_id                UUID,
    venue_capacity_snapshot INTEGER      NOT NULL,
    poster_asset_id         VARCHAR(512),
    event_title             VARCHAR(255),
    venue_name              VARCHAR(255),
    venue_city              VARCHAR(100),
    event_date              TIMESTAMPTZ,
    issued_at               TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status                  VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    revocation_code         VARCHAR(50),
    revocation_detail       VARCHAR(500),
    version                 BIGINT       NOT NULL DEFAULT 0,

    CONSTRAINT pk_passport_stamps PRIMARY KEY (id),
    CONSTRAINT uq_passport_stamps_ticket UNIQUE (ticket_id),
    CONSTRAINT ck_passport_stamps_status CHECK (status IN ('ACTIVE', 'REVOKED')),
    CONSTRAINT ck_passport_stamps_venue_capacity_snapshot CHECK (venue_capacity_snapshot >= 0)
);

CREATE INDEX idx_passport_stamps_event ON passport_stamps (event_id);
CREATE INDEX idx_passport_stamps_user_latest ON passport_stamps (user_id, status, issued_at DESC);

COMMENT ON TABLE passport_stamps IS 'Sellos por asistir a un concierto. Copian los datos del concierto para conservarlos.';

CREATE TABLE cultural_badges (
    id                UUID         NOT NULL,
    user_id           UUID         NOT NULL,
    badge_type        VARCHAR(30)  NOT NULL,
    earned_at         TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    criteria_snapshot VARCHAR(500),

    CONSTRAINT pk_cultural_badges PRIMARY KEY (id),
    CONSTRAINT uq_cultural_badges_user_badge_type UNIQUE (user_id, badge_type),
    CONSTRAINT ck_cultural_badges_badge_type CHECK (badge_type IN (
        'FIRST_CONCERT', 'LOCAL_GUARDIAN', 'NOMAD', 'EARLY_DISCOVERER'))
);

COMMENT ON TABLE cultural_badges IS 'Insignias conseguidas; una de cada tipo.';

CREATE TABLE early_access_configs (
    event_id  UUID        NOT NULL,
    enabled   BOOLEAN     NOT NULL DEFAULT FALSE,
    min_level VARCHAR(20) NOT NULL DEFAULT 'SILVER',
    quota     INTEGER     NOT NULL DEFAULT 0,
    version   BIGINT      NOT NULL DEFAULT 0,

    CONSTRAINT pk_early_access_configs PRIMARY KEY (event_id),
    CONSTRAINT ck_early_access_configs_min_level CHECK (min_level IN ('BRONZE', 'SILVER', 'GOLD', 'PLATINUM')),
    CONSTRAINT ck_early_access_configs_quota CHECK (quota >= 0)
);

COMMENT ON TABLE early_access_configs IS 'Acceso anticipado a la venta de un concierto según el nivel del pasaporte.';

CREATE TABLE early_access_redemptions (
    id          UUID        NOT NULL,
    user_id     UUID        NOT NULL,
    event_id    UUID        NOT NULL,
    redeemed_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_early_access_redemptions PRIMARY KEY (id),
    CONSTRAINT uq_early_access_redemptions_user_event UNIQUE (user_id, event_id)
);

CREATE INDEX idx_early_access_redemptions_event ON early_access_redemptions (event_id);

COMMENT ON TABLE early_access_redemptions IS 'Quién ha canjeado un acceso anticipado.';
