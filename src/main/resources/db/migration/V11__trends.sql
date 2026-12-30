-- Tendencias: medios musicales y sus crónicas.

-- ── Medios y crónicas (trends) ──────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE feed_sources (
    id              UUID          NOT NULL,
    name            VARCHAR(150)  NOT NULL,
    feed_url        VARCHAR(2048) NOT NULL,
    source_url      VARCHAR(2048),
    status          VARCHAR(20)   NOT NULL DEFAULT 'PENDING_APPROVAL',
    requested_at    TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_by     UUID,
    reviewed_at     TIMESTAMPTZ,
    last_fetched_at TIMESTAMPTZ,
    version         BIGINT        NOT NULL DEFAULT 0,

    CONSTRAINT pk_feed_sources PRIMARY KEY (id),
    CONSTRAINT uq_feed_sources_feed_url UNIQUE (feed_url),
    CONSTRAINT ck_feed_sources_status CHECK (status IN ('PENDING_APPROVAL', 'APPROVED', 'REJECTED'))
);

CREATE INDEX idx_feed_sources_status ON feed_sources (status);

COMMENT ON TABLE feed_sources IS 'Medios musicales de los que se leen crónicas.';

CREATE TABLE chronicles (
    id                    UUID          NOT NULL,
    feed_source_id        UUID          NOT NULL,
    title                 VARCHAR(500)  NOT NULL,
    excerpt               VARCHAR(250)  NOT NULL,
    link                  VARCHAR(2048) NOT NULL,
    guid                  VARCHAR(500)  NOT NULL,
    source_name           VARCHAR(150)  NOT NULL,
    source_url            VARCHAR(2048),
    original_published_at TIMESTAMPTZ   NOT NULL,
    ingested_at           TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status                VARCHAR(20)   NOT NULL DEFAULT 'PUBLISHED',
    version               BIGINT        NOT NULL DEFAULT 0,

    CONSTRAINT pk_chronicles PRIMARY KEY (id),
    CONSTRAINT uq_chronicles_link UNIQUE (link),
    CONSTRAINT fk_chronicles_feed_source FOREIGN KEY (feed_source_id) REFERENCES feed_sources (id) ON DELETE CASCADE,
    CONSTRAINT ck_chronicles_status CHECK (status IN ('PUBLISHED', 'HIDDEN'))
);

CREATE INDEX idx_chronicles_status_published_at ON chronicles (status, original_published_at DESC);
CREATE UNIQUE INDEX uq_chronicles_feed_source_guid ON chronicles (feed_source_id, guid);

COMMENT ON TABLE chronicles IS 'Crónicas publicadas por esos medios: titular, extracto y enlace.';
