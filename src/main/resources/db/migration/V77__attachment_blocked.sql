-- ─────────────────────────────────────────────────────────────────────────
-- V77: adjuntos bloqueados por seguridad.
--
-- Un adjunto cuyo contenido no corresponde a su extensión, que no es un formato permitido o que el
-- antivirus marca como malicioso se registra como BLOCKED (sin objeto en almacenamiento, storage_key
-- vacío) para que la promotora vea que llegó y por qué no se puede abrir.
-- ─────────────────────────────────────────────────────────────────────────
ALTER TABLE email_attachments ADD COLUMN block_reason VARCHAR(300);

ALTER TABLE email_attachments DROP CONSTRAINT chk_attachment_status;
ALTER TABLE email_attachments ADD CONSTRAINT chk_attachment_status
    CHECK (review_status IN ('PENDING_REVIEW', 'ACCEPTED', 'REJECTED', 'BLOCKED'));
