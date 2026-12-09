-- ─────────────────────────────────────────────────────────────────────────
-- V75: respuestas desde la app y diagnóstico del pipeline.
--
--   · direction  → INBOUND (recibido) | OUTBOUND (enviado por la promotora, desde la app
--                  o desde Gmail). Los OUTBOUND no pasan por el pipeline de IA y permiten
--                  mostrar la conversación completa de un hilo.
--   · last_error → motivo del último fallo de procesado, para mostrarlo en la revisión.
-- ─────────────────────────────────────────────────────────────────────────
ALTER TABLE email_messages ADD COLUMN direction  VARCHAR(10) NOT NULL DEFAULT 'INBOUND';
ALTER TABLE email_messages ADD COLUMN last_error VARCHAR(1000);

ALTER TABLE email_messages ADD CONSTRAINT chk_email_direction
    CHECK (direction IN ('INBOUND', 'OUTBOUND'));

-- Hilo de la promotora en orden cronológico (vista de conversación y herencia de vínculo)
CREATE INDEX idx_email_promoter_thread ON email_messages (promoter_id, thread_id_external, received_at);
