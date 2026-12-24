-- Bandeja de correo de la promotora y lo que la IA extrae de ella. Va antes que finanzas: un gasto puede venir de un adjunto.

-- ── Conexión con Gmail y consumo de IA (email) ──────────────────────────────────────────────────────────────────────

CREATE TABLE promoter_gmail_tokens (
    promoter_id         UUID         NOT NULL,
    access_token        TEXT         NOT NULL,
    refresh_token       TEXT         NOT NULL,
    token_expiry        TIMESTAMPTZ,
    gmail_address       VARCHAR(300),
    watch_expiry        TIMESTAMPTZ,
    connected_at        TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_history_id     BIGINT,
    status              VARCHAR(20)  NOT NULL DEFAULT 'CONNECTED',
    last_error          VARCHAR(30),
    last_synced_at      TIMESTAMPTZ,
    syncing_until       TIMESTAMPTZ,
    notified_history_id BIGINT,
    version             BIGINT       NOT NULL DEFAULT 0,

    CONSTRAINT pk_promoter_gmail_tokens PRIMARY KEY (promoter_id),
    CONSTRAINT fk_promoter_gmail_tokens_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id),
    CONSTRAINT ck_promoter_gmail_tokens_status CHECK (status IN ('CONNECTED', 'ERROR', 'EXPIRED')),
    CONSTRAINT ck_promoter_gmail_tokens_last_error CHECK (last_error IN (
        'AUTHORIZATION_LOST', 'GMAIL_UNAVAILABLE', 'MESSAGES_PENDING', 'UNEXPECTED'))
);

CREATE INDEX idx_promoter_gmail_tokens_address ON promoter_gmail_tokens (lower(gmail_address));

COMMENT ON TABLE promoter_gmail_tokens IS 'Cuenta de Gmail conectada de cada promotora. Los tokens van cifrados.';

CREATE TABLE ai_usage (
    promoter_id UUID    NOT NULL,
    day         DATE    NOT NULL,
    calls       INTEGER NOT NULL DEFAULT 0,
    tokens      BIGINT  NOT NULL DEFAULT 0,

    CONSTRAINT pk_ai_usage PRIMARY KEY (promoter_id, day),
    CONSTRAINT fk_ai_usage_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE CASCADE,
    CONSTRAINT ck_ai_usage_non_negative CHECK (calls >= 0 AND tokens >= 0)
);

COMMENT ON TABLE ai_usage IS 'Llamadas y tokens de IA que gasta cada promotora al día.';

-- ── Correos (email) ─────────────────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE email_messages (
    id                        UUID          NOT NULL,
    promoter_id               UUID          NOT NULL,
    event_id                  UUID,
    message_id_external       VARCHAR(500)  NOT NULL,
    thread_id_external        VARCHAR(500),
    from_address              VARCHAR(300)  NOT NULL,
    from_name                 VARCHAR(200),
    to_addresses              JSONB,
    subject                   VARCHAR(500),
    body_text                 TEXT,
    body_html                 TEXT,
    raw_headers               JSONB,
    classification            VARCHAR(50),
    classification_confidence NUMERIC(4, 2),
    processing_status         VARCHAR(20)   NOT NULL DEFAULT 'PENDING',
    processing_attempts       INTEGER       NOT NULL DEFAULT 0,
    last_attempt_at           TIMESTAMPTZ,
    processed_at              TIMESTAMPTZ,
    received_at               TIMESTAMPTZ   NOT NULL,
    show_id                   UUID,
    link_status               VARCHAR(12)   NOT NULL DEFAULT 'UNASSIGNED',
    direction                 VARCHAR(10)   NOT NULL DEFAULT 'INBOUND',
    last_error                VARCHAR(30),
    attachment_names          JSONB,
    next_attempt_at           TIMESTAMPTZ,
    version                   BIGINT        NOT NULL DEFAULT 0,
    created_at                TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_email_messages PRIMARY KEY (id),
    CONSTRAINT uq_email_messages_promoter_message_id_external UNIQUE (promoter_id, message_id_external),
    CONSTRAINT fk_email_messages_event FOREIGN KEY (event_id) REFERENCES events (id),
    CONSTRAINT fk_email_messages_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id),
    CONSTRAINT fk_email_messages_show FOREIGN KEY (show_id) REFERENCES shows (id) ON DELETE SET NULL,
    CONSTRAINT ck_email_messages_classification CHECK (classification IN (
        'RIDER', 'CACHE', 'HORARIO', 'CONTRATO', 'LOGISTICA', 'CONFIRMACION', 'CAMBIO', 'LIQUIDACION', 'FACTURA',
        'CONTINUATION', 'OTRO')),
    CONSTRAINT ck_email_messages_processing_status CHECK (processing_status IN (
        'PENDING', 'PROCESSING', 'DONE', 'FAILED', 'DEAD_LETTER')),
    CONSTRAINT ck_email_messages_link_status CHECK (link_status IN ('UNASSIGNED', 'LINKED', 'GENERAL')),
    CONSTRAINT ck_email_messages_direction CHECK (direction IN ('INBOUND', 'OUTBOUND')),
    CONSTRAINT ck_email_messages_last_error CHECK (last_error IN (
        'AI_UNAVAILABLE', 'AI_BAD_RESPONSE', 'AI_LIMIT_REACHED', 'UNEXPECTED')),
    CONSTRAINT ck_email_messages_processing_attempts CHECK (processing_attempts >= 0)
);

CREATE INDEX idx_email_messages_event_received_at ON email_messages (event_id, received_at DESC);
CREATE INDEX idx_email_messages_promoter_received_at ON email_messages (promoter_id, received_at DESC);
CREATE INDEX idx_email_messages_promoter_thread ON email_messages (promoter_id, thread_id_external, received_at);
CREATE INDEX idx_email_messages_show_received_at ON email_messages (show_id, received_at DESC) WHERE show_id IS NOT NULL;
CREATE INDEX idx_email_messages_to_process ON email_messages (processing_status, next_attempt_at) WHERE processing_status = ANY ((ARRAY['PENDING', 'PROCESSING', 'FAILED']));
CREATE INDEX idx_email_messages_unassigned ON email_messages (promoter_id, received_at DESC) WHERE link_status = 'UNASSIGNED';

COMMENT ON TABLE email_messages IS 'Correos recibidos y enviados, su clasificación y en qué punto va su procesamiento.';

CREATE TABLE email_attachments (
    id            UUID         NOT NULL,
    email_id      UUID         NOT NULL,
    promoter_id   UUID         NOT NULL,
    part_id       VARCHAR(100) NOT NULL,
    filename      VARCHAR(300) NOT NULL,
    mime_type     VARCHAR(150) NOT NULL,
    size_bytes    BIGINT       NOT NULL,
    sha256        VARCHAR(64)  NOT NULL,
    storage_key   VARCHAR(500) NOT NULL,
    kind          VARCHAR(20)  NOT NULL DEFAULT 'OTRO',
    review_status VARCHAR(20)  NOT NULL DEFAULT 'PENDING_REVIEW',
    reviewed_at   TIMESTAMPTZ,
    block_reason  VARCHAR(300),
    version       BIGINT       NOT NULL DEFAULT 0,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_email_attachments PRIMARY KEY (id),
    CONSTRAINT uq_email_attachments_email_part UNIQUE (email_id, part_id),
    CONSTRAINT fk_email_attachments_email FOREIGN KEY (email_id) REFERENCES email_messages (id) ON DELETE CASCADE,
    CONSTRAINT fk_email_attachments_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id),
    CONSTRAINT ck_email_attachments_kind CHECK (kind IN ('CONTRATO', 'RIDER', 'LIQUIDACION', 'FACTURA', 'OTRO')),
    CONSTRAINT ck_email_attachments_review_status CHECK (review_status IN (
        'PENDING_REVIEW', 'ACCEPTED', 'REJECTED', 'BLOCKED')),
    CONSTRAINT ck_email_attachments_size_bytes CHECK (size_bytes >= 0)
);

CREATE INDEX idx_email_attachments_pending ON email_attachments (promoter_id, created_at DESC) WHERE review_status = 'PENDING_REVIEW';
CREATE INDEX idx_email_attachments_promoter ON email_attachments (promoter_id);

COMMENT ON TABLE email_attachments IS 'Adjuntos de un correo; el fichero está en S3.';

CREATE TABLE email_entities (
    id              UUID          NOT NULL,
    email_id        UUID          NOT NULL,
    entity_type     VARCHAR(50)   NOT NULL,
    entity_key      VARCHAR(200),
    entity_value    TEXT          NOT NULL,
    confidence      NUMERIC(4, 2),
    source_snippet  TEXT,
    requires_action BOOLEAN       NOT NULL DEFAULT FALSE,
    actioned_at     TIMESTAMPTZ,
    version         BIGINT        NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_email_entities PRIMARY KEY (id),
    CONSTRAINT fk_email_entities_email FOREIGN KEY (email_id) REFERENCES email_messages (id) ON DELETE CASCADE,
    CONSTRAINT ck_email_entities_entity_type CHECK (entity_type IN (
        'DATE', 'AMOUNT', 'RIDER_ITEM', 'ARTIST_NAME', 'VENUE_NAME', 'CONTACT_NAME', 'SCHEDULE_ITEM', 'CONDITION',
        'ACCOMMODATION', 'TRANSPORT', 'CHANGE_DETECTED'))
);

CREATE INDEX idx_email_entities_action ON email_entities (requires_action) WHERE requires_action;
CREATE INDEX idx_email_entities_email ON email_entities (email_id);

COMMENT ON TABLE email_entities IS 'Fechas, importes y otros datos que la IA saca de un correo.';

CREATE TABLE email_draft_replies (
    id          UUID         NOT NULL,
    email_id    UUID         NOT NULL,
    promoter_id UUID         NOT NULL,
    draft_type  VARCHAR(50)  NOT NULL,
    subject     VARCHAR(500),
    body        TEXT         NOT NULL,
    edited_body TEXT,
    status      VARCHAR(30)  NOT NULL DEFAULT 'PENDING_REVIEW',
    approved_at TIMESTAMPTZ,
    sent_at     TIMESTAMPTZ,
    version     BIGINT       NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_email_draft_replies PRIMARY KEY (id),
    CONSTRAINT fk_email_draft_replies_email FOREIGN KEY (email_id) REFERENCES email_messages (id),
    CONSTRAINT fk_email_draft_replies_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id),
    CONSTRAINT ck_email_draft_replies_status CHECK (status IN ('PENDING_REVIEW', 'APPROVED', 'SENT', 'DISCARDED'))
);

CREATE INDEX idx_email_draft_replies_approved ON email_draft_replies (approved_at) WHERE status = 'APPROVED';
CREATE INDEX idx_email_draft_replies_email ON email_draft_replies (email_id);
CREATE INDEX idx_email_draft_replies_promoter_status ON email_draft_replies (promoter_id, status);

COMMENT ON TABLE email_draft_replies IS 'Respuestas que propone la IA. No se envían sin aprobación.';

-- ── Lo que se saca de las conversaciones (email) ────────────────────────────────────────────────────────────────────

CREATE TABLE email_rider_versions (
    id              UUID        NOT NULL,
    event_id        UUID        NOT NULL,
    version_number  INTEGER     NOT NULL,
    source_email_id UUID,
    rider_data      JSONB       NOT NULL,
    diff_from_prev  JSONB,
    created_by      VARCHAR(20) NOT NULL DEFAULT 'AI',
    notes           TEXT,
    confirmed_at    TIMESTAMPTZ,
    version         BIGINT      NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_email_rider_versions PRIMARY KEY (id),
    CONSTRAINT uq_email_rider_versions_event_version_number UNIQUE (event_id, version_number),
    CONSTRAINT fk_email_rider_versions_source_email FOREIGN KEY (source_email_id) REFERENCES email_messages (id),
    CONSTRAINT fk_email_rider_versions_event FOREIGN KEY (event_id) REFERENCES events (id),
    CONSTRAINT ck_email_rider_versions_created_by CHECK (created_by IN ('AI', 'MANUAL')),
    CONSTRAINT ck_email_rider_versions_version_number CHECK (version_number >= 1)
);

CREATE INDEX idx_email_rider_versions_source_email ON email_rider_versions (source_email_id);

COMMENT ON TABLE email_rider_versions IS 'Versiones del rider que llegan por correo. No valen hasta que alguien las confirma.';

CREATE TABLE thread_negotiations (
    id                 UUID         NOT NULL,
    promoter_id        UUID         NOT NULL,
    thread_id_external VARCHAR(500) NOT NULL,
    subject            VARCHAR(500),
    summary            TEXT         NOT NULL,
    status             VARCHAR(20)  NOT NULL,
    terms              JSONB        NOT NULL DEFAULT '[]',
    changes            JSONB        NOT NULL DEFAULT '[]',
    open_points        JSONB        NOT NULL DEFAULT '[]',
    message_count      INTEGER      NOT NULL DEFAULT 0,
    last_email_id      UUID,
    last_email_at      TIMESTAMPTZ,
    version            BIGINT       NOT NULL DEFAULT 0,
    created_at         TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_thread_negotiations PRIMARY KEY (id),
    CONSTRAINT uq_thread_negotiations_promoter_thread_id_external UNIQUE (promoter_id, thread_id_external),
    CONSTRAINT fk_thread_negotiations_last_email FOREIGN KEY (last_email_id) REFERENCES email_messages (id) ON DELETE SET NULL,
    CONSTRAINT fk_thread_negotiations_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id),
    CONSTRAINT ck_thread_negotiations_status CHECK (status IN ('OPEN', 'AGREED', 'STALLED', 'UNKNOWN')),
    CONSTRAINT ck_thread_negotiations_message_count CHECK (message_count >= 0)
);

CREATE INDEX idx_thread_negotiations_last_email ON thread_negotiations (last_email_id);

COMMENT ON TABLE thread_negotiations IS 'Resumen de lo que se negocia en una conversación.';
