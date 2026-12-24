-- Dos cambios a la vez sobre lo mismo: el segundo recibe un 409 en lugar de pisar al primero.
ALTER TABLE email_messages        ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE email_entities        ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE email_rider_versions  ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE email_draft_replies   ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE email_attachments     ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE thread_negotiations   ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE promoter_gmail_tokens ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- V69 pasó a promoters las claves ajenas del módulo, pero estas dos se crearon después apuntando a users.
ALTER TABLE email_attachments   DROP CONSTRAINT fk_attachment_promoter;
ALTER TABLE email_attachments   ADD CONSTRAINT fk_attachment_promoter  FOREIGN KEY (promoter_id) REFERENCES promoters(id);
ALTER TABLE thread_negotiations DROP CONSTRAINT fk_negotiation_promoter;
ALTER TABLE thread_negotiations ADD CONSTRAINT fk_negotiation_promoter FOREIGN KEY (promoter_id) REFERENCES promoters(id);

-- El identificador de Gmail es de cada buzón: dos promotoras pueden recibir el mismo correo.
ALTER TABLE email_messages DROP CONSTRAINT uq_email_external_id;
ALTER TABLE email_messages ADD CONSTRAINT uq_email_promoter_external_id UNIQUE (promoter_id, message_id_external);

-- El error era el mensaje de una excepción y podía llevar detalles del proveedor. Ahora es un código.
UPDATE email_messages SET last_error = 'UNEXPECTED' WHERE last_error IS NOT NULL;
ALTER TABLE email_messages ALTER COLUMN last_error TYPE VARCHAR(30);
ALTER TABLE email_messages ADD CONSTRAINT chk_email_last_error CHECK (last_error IN
    ('AI_UNAVAILABLE', 'AI_BAD_RESPONSE', 'AI_LIMIT_REACHED', 'UNEXPECTED'));

-- Cuándo toca volver a clasificar un correo que falló.
ALTER TABLE email_messages ADD COLUMN next_attempt_at TIMESTAMPTZ;
UPDATE email_messages SET next_attempt_at = CURRENT_TIMESTAMP WHERE processing_status = 'FAILED';
DROP INDEX idx_email_status;
CREATE INDEX idx_email_to_process ON email_messages (processing_status, next_attempt_at)
    WHERE processing_status IN ('PENDING', 'PROCESSING', 'FAILED');

-- El rider que saca la IA de un correo es una propuesta hasta que la promotora lo confirma. Los que ya había se dan por buenos: hasta ahora
-- valían desde el principio.
ALTER TABLE email_rider_versions ADD COLUMN confirmed_at TIMESTAMPTZ;
UPDATE email_rider_versions SET confirmed_at = created_at;

-- Estado de la sincronización con Gmail.
ALTER TABLE promoter_gmail_tokens
    ADD COLUMN status              VARCHAR(20) NOT NULL DEFAULT 'CONNECTED',
    ADD COLUMN last_error          VARCHAR(30),
    ADD COLUMN last_synced_at      TIMESTAMPTZ,
    ADD COLUMN syncing_until       TIMESTAMPTZ,
    ADD COLUMN notified_history_id BIGINT;
ALTER TABLE promoter_gmail_tokens ADD CONSTRAINT chk_gmail_status CHECK (status IN ('CONNECTED', 'ERROR', 'EXPIRED'));
ALTER TABLE promoter_gmail_tokens ADD CONSTRAINT chk_gmail_last_error CHECK (last_error IN
    ('AUTHORIZATION_LOST', 'GMAIL_UNAVAILABLE', 'MESSAGES_PENDING', 'UNEXPECTED'));

-- Tokens de Claude que gasta cada promotora cada día, para no pasar de su límite.
CREATE TABLE ai_usage (
    promoter_id UUID    NOT NULL,
    day         DATE    NOT NULL,
    calls       INTEGER NOT NULL DEFAULT 0,
    tokens      BIGINT  NOT NULL DEFAULT 0,

    CONSTRAINT pk_ai_usage          PRIMARY KEY (promoter_id, day),
    CONSTRAINT fk_ai_usage_promoter FOREIGN KEY (promoter_id) REFERENCES promoters(id) ON DELETE CASCADE,
    CONSTRAINT chk_ai_usage         CHECK (calls >= 0 AND tokens >= 0)
);

-- Índices que faltaban en claves ajenas y en la búsqueda de cada aviso de Gmail.
CREATE INDEX idx_rider_version_source_email ON email_rider_versions (source_email_id);
CREATE INDEX idx_negotiation_last_email     ON thread_negotiations (last_email_id);
CREATE INDEX idx_gmail_tokens_address       ON promoter_gmail_tokens (lower(gmail_address));
CREATE INDEX idx_drafts_approved            ON email_draft_replies (approved_at) WHERE status = 'APPROVED';
-- Los cubre idx_email_promoter_thread.
DROP INDEX idx_email_thread;
