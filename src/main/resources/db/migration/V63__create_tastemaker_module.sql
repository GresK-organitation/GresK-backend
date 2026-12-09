-- ─────────────────────────────────────────────────────────────────────────────
-- V63: módulo Tastemaker — red de creadores de gusto + agenda editorial embebida
--
-- Cohorte cerrada por invitación: un admin da de alta el perfil directamente
-- en estado VERIFIED, no existe flujo de auto-registro. La identidad se
-- ancla a account_id (universal: promotor, user normal o un rol sin tabla
-- propia como sello/periodista), nunca a un user_id/promoter_id de un
-- módulo concreto.
--
-- El follow es una relación propia — no existe en el repo un follow graph
-- genérico que reutilizar; reproduce exactamente la forma de
-- curation.list_followers (PK compuesta, ON DELETE CASCADE).
--
-- El flag `sponsored` es obligatorio desde el día uno (aunque v1 no mueve
-- dinero) y `conflict_of_interest` es un snapshot calculado por el servidor
-- en el momento de publicar, no un trigger de base de datos — ver
-- PublishRecommendationUseCase para qué casos cubre y cuáles no (no existe
-- ownership de venues ni relación de sello↔artista fichado en este dominio).
--
-- recommendation_attributions conecta con el módulo ticket (ticket_id,
-- user_id, event_id) sin FK — es cross-módulo, mismo criterio que
-- passport_stamps.ticket_id — con UNIQUE(ticket_id) para que el listener
-- async que la escribe sea idempotente ante reintentos.
-- ─────────────────────────────────────────────────────────────────────────────

CREATE TABLE tastemaker_profiles (
    id            UUID         NOT NULL,
    account_id    UUID         NOT NULL,
    type          VARCHAR(20)  NOT NULL,
    display_name  VARCHAR(150) NOT NULL,
    bio           VARCHAR(1000),
    status        VARCHAR(20)  NOT NULL DEFAULT 'VERIFIED',
    created_at    TIMESTAMPTZ  NOT NULL,
    verified_at   TIMESTAMPTZ,
    updated_at    TIMESTAMPTZ  NOT NULL,

    CONSTRAINT pk_tastemaker_profiles         PRIMARY KEY (id),
    CONSTRAINT fk_tastemaker_profiles_account FOREIGN KEY (account_id) REFERENCES accounts (id) ON DELETE RESTRICT,
    CONSTRAINT uq_tastemaker_profiles_account UNIQUE (account_id),
    CONSTRAINT chk_tastemaker_profiles_type   CHECK (type IN ('PROMOTER', 'LABEL', 'JOURNALIST', 'LOCAL_ARTIST', 'MEDIA_OUTLET')),
    CONSTRAINT chk_tastemaker_profiles_status CHECK (status IN ('VERIFIED', 'REVOKED'))
);

CREATE INDEX idx_tastemaker_profiles_status ON tastemaker_profiles (status);


-- ── Follow relationship ──────────────────────────────────────────────────────

CREATE TABLE tastemaker_followers (
    tastemaker_id UUID        NOT NULL,
    user_id       UUID        NOT NULL,
    followed_at   TIMESTAMPTZ NOT NULL,

    CONSTRAINT pk_tastemaker_followers            PRIMARY KEY (tastemaker_id, user_id),
    CONSTRAINT fk_tastemaker_followers_tastemaker FOREIGN KEY (tastemaker_id) REFERENCES tastemaker_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_tastemaker_followers_user       FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX idx_tastemaker_followers_tastemaker_id ON tastemaker_followers (tastemaker_id);
CREATE INDEX idx_tastemaker_followers_user_id ON tastemaker_followers (user_id);


-- ── Recommendations ──────────────────────────────────────────────────────────

CREATE TABLE recommendations (
    id                    UUID         NOT NULL,
    tastemaker_id         UUID         NOT NULL,
    target_type           VARCHAR(20)  NOT NULL,
    target_id             UUID         NOT NULL,
    note                  VARCHAR(1000),
    sponsored             BOOLEAN      NOT NULL DEFAULT false,
    sponsor_name          VARCHAR(150),
    status                VARCHAR(20)  NOT NULL DEFAULT 'DRAFT',
    conflict_of_interest  BOOLEAN      NOT NULL DEFAULT false,
    created_at            TIMESTAMPTZ  NOT NULL,
    published_at          TIMESTAMPTZ,
    retracted_at          TIMESTAMPTZ,
    updated_at            TIMESTAMPTZ  NOT NULL,

    CONSTRAINT pk_recommendations              PRIMARY KEY (id),
    CONSTRAINT fk_recommendations_tastemaker   FOREIGN KEY (tastemaker_id) REFERENCES tastemaker_profiles (id) ON DELETE CASCADE,
    CONSTRAINT chk_recommendations_target_type CHECK (target_type IN ('EVENT', 'ARTIST', 'VENUE', 'CURATED_LIST')),
    CONSTRAINT chk_recommendations_status      CHECK (status IN ('DRAFT', 'PUBLISHED', 'RETRACTED')),
    CONSTRAINT chk_recommendations_sponsorship CHECK (
        (sponsored = false AND sponsor_name IS NULL) OR (sponsored = true AND sponsor_name IS NOT NULL)
    )
);

CREATE INDEX idx_recommendations_tastemaker_status ON recommendations (tastemaker_id, status, published_at DESC);
CREATE INDEX idx_recommendations_target ON recommendations (target_type, target_id);


-- ── Sale attribution (cross-module fact, populated from ticket via event listener) ─

CREATE TABLE recommendation_attributions (
    id                 UUID        NOT NULL,
    recommendation_id  UUID        NOT NULL,
    tastemaker_id      UUID        NOT NULL,
    ticket_id          UUID        NOT NULL,
    user_id            UUID        NOT NULL,
    event_id           UUID        NOT NULL,
    attributed_at      TIMESTAMPTZ NOT NULL,

    CONSTRAINT pk_recommendation_attributions        PRIMARY KEY (id),
    CONSTRAINT fk_recommendation_attributions_rec    FOREIGN KEY (recommendation_id) REFERENCES recommendations (id) ON DELETE CASCADE,
    CONSTRAINT uq_recommendation_attributions_ticket UNIQUE (ticket_id)
);

CREATE INDEX idx_recommendation_attributions_tastemaker ON recommendation_attributions (tastemaker_id);
