-- ─────────────────────────────────────────────────────────────────────────
-- V76: adjuntos de los emails (contratos, riders, liquidaciones…).
--
-- Los ficheros viven en almacenamiento externo compatible con S3; aquí solo se guardan los
-- metadatos y la clave del objeto. La producción de un adjunto es la de su email (join por
-- email_messages.show_id), así que vincular un email mueve sus adjuntos sin tocar esta tabla.
--
--   · kind          → tipo documental detectado por reglas (la promotora puede corregirlo al validar)
--   · review_status → PENDING_REVIEW (recién llegado) | ACCEPTED (validado por la promotora) | REJECTED
--   · part_id       → id de la parte MIME en Gmail; con email_id evita duplicar al re-sincronizar
-- ─────────────────────────────────────────────────────────────────────────
CREATE TABLE email_attachments (
    id            UUID          NOT NULL,
    email_id      UUID          NOT NULL,
    promoter_id   UUID          NOT NULL,

    part_id       VARCHAR(100)  NOT NULL,
    filename      VARCHAR(300)  NOT NULL,
    mime_type     VARCHAR(150)  NOT NULL,
    size_bytes    BIGINT        NOT NULL,
    sha256        VARCHAR(64)   NOT NULL,
    storage_key   VARCHAR(500)  NOT NULL,

    kind          VARCHAR(20)   NOT NULL DEFAULT 'OTRO',
    review_status VARCHAR(20)   NOT NULL DEFAULT 'PENDING_REVIEW',
    reviewed_at   TIMESTAMPTZ,

    created_at    TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_email_attachments    PRIMARY KEY (id),
    CONSTRAINT uq_attachment_part      UNIQUE (email_id, part_id),
    CONSTRAINT fk_attachment_email     FOREIGN KEY (email_id)    REFERENCES email_messages(id) ON DELETE CASCADE,
    CONSTRAINT fk_attachment_promoter  FOREIGN KEY (promoter_id) REFERENCES users(id),
    CONSTRAINT chk_attachment_kind     CHECK (kind IN ('CONTRATO', 'RIDER', 'LIQUIDACION', 'FACTURA', 'OTRO')),
    CONSTRAINT chk_attachment_status   CHECK (review_status IN ('PENDING_REVIEW', 'ACCEPTED', 'REJECTED'))
);

CREATE INDEX idx_attachments_email   ON email_attachments (email_id);
CREATE INDEX idx_attachments_pending ON email_attachments (promoter_id, created_at DESC)
    WHERE review_status = 'PENDING_REVIEW';
