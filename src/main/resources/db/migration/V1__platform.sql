-- Plataforma técnica: lo que no pertenece a ningún módulo.

-- ── Jobs, eventos y enlaces compartidos ─────────────────────────────────────────────────────────────────────────────

CREATE TABLE shedlock (
    name       VARCHAR(64)  NOT NULL,
    lock_until TIMESTAMPTZ  NOT NULL,
    locked_at  TIMESTAMPTZ  NOT NULL,
    locked_by  VARCHAR(255) NOT NULL,

    CONSTRAINT pk_shedlock PRIMARY KEY (name)
);

COMMENT ON TABLE shedlock IS 'Qué instancia ejecuta cada job programado (ShedLock).';

CREATE TABLE event_publication (
    id               UUID        NOT NULL,
    listener_id      TEXT        NOT NULL,
    event_type       TEXT        NOT NULL,
    serialized_event TEXT        NOT NULL,
    publication_date TIMESTAMPTZ NOT NULL,
    completion_date  TIMESTAMPTZ,

    CONSTRAINT pk_event_publication PRIMARY KEY (id)
);

CREATE INDEX idx_event_publication_completion_date ON event_publication (completion_date);
CREATE INDEX idx_event_publication_serialized_event ON event_publication USING hash (serialized_event);

COMMENT ON TABLE event_publication IS 'Entregas de eventos de dominio sin terminar; se reintentan y se borran al completarse (Spring Modulith, ADR-007).';

CREATE TABLE share_links (
    token           VARCHAR(36) NOT NULL,
    expires_at      TIMESTAMPTZ,
    first_viewed_at TIMESTAMPTZ,
    last_viewed_at  TIMESTAMPTZ,
    view_count      INTEGER     NOT NULL DEFAULT 0,

    CONSTRAINT pk_share_links PRIMARY KEY (token),
    CONSTRAINT ck_share_links_view_count CHECK (view_count >= 0)
);

COMMENT ON TABLE share_links IS 'Caducidad y visitas de los enlaces públicos de contratos y riders.';
