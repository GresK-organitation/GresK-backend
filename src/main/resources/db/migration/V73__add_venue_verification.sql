-- ─────────────────────────────────────────────────────────────────────────
-- V73: verificación de recintos por el equipo de Gresk.
--
-- La ficha técnica (capa 1: aforos, curfew, carga/descarga, evacuación, licencias)
-- la mantiene Gresk. Un recinto dado de alta por una promotora nace como
-- PENDING_VERIFICATION — la promotora que lo propuso puede completarlo mientras
-- tanto — y pasa a VERIFIED cuando un ADMIN lo revisa, momento en que queda
-- bloqueado para las promotoras.
--
-- Los recintos existentes no los ha revisado nadie de Gresk, así que se marcan
-- como pendientes de verificación.
-- ─────────────────────────────────────────────────────────────────────────

ALTER TABLE venues ADD COLUMN verification_status VARCHAR(30) NOT NULL DEFAULT 'PENDING_VERIFICATION';
ALTER TABLE venues ADD COLUMN verified_at TIMESTAMPTZ;
ALTER TABLE venues ADD COLUMN verified_by VARCHAR(255);

ALTER TABLE venues ADD CONSTRAINT ck_venues_verification_status
    CHECK (verification_status IN ('PENDING_VERIFICATION', 'VERIFIED'));

CREATE INDEX idx_venues_verification_status ON venues (verification_status);
