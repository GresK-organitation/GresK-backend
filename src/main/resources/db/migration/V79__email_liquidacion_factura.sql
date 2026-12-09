-- ─────────────────────────────────────────────────────────────────────────
-- V79: nuevas clasificaciones de email LIQUIDACION y FACTURA, y nombres de los adjuntos.
--
--   · LIQUIDACION → liquidaciones de bar, taquilla o evento
--   · FACTURA     → facturas y albaranes
--   · attachment_names → nombres de los ficheros adjuntos del email (solo metadatos, sin contenido).
--     Los clasificadores los usan como señal: un email sin cuerpo útil, solo con "liquidacion_bar.xlsx",
--     se clasifica por el nombre del fichero.
-- ─────────────────────────────────────────────────────────────────────────
ALTER TABLE email_messages DROP CONSTRAINT chk_email_classification;
ALTER TABLE email_messages ADD CONSTRAINT chk_email_classification CHECK (classification IN
    ('RIDER', 'CACHE', 'HORARIO', 'CONTRATO', 'LOGISTICA', 'CONFIRMACION', 'CAMBIO', 'CONTINUATION',
     'LIQUIDACION', 'FACTURA', 'OTRO')
    OR classification IS NULL);

ALTER TABLE email_messages ADD COLUMN attachment_names JSONB;
