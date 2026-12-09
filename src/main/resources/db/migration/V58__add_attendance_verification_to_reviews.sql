-- ─────────────────────────────────────────────────────────────────────────────
-- V58: attendance verification badge on reviews
--
-- Hasta ahora SubmitReviewUseCase solo exigía que el ticket existiera y
-- perteneciera al usuario/evento, sin comprobar que se hubiera canjeado en el
-- recinto (TicketStatus.USED). Esta columna endurece esa validación:
--   TICKET_VERIFIED — el ticket del usuario para este evento está USED
--   UNVERIFIED       — el ticket existe pero nunca se marcó como usado
--
-- Solo las reseñas TICKET_VERIFIED ponderan en EventRatingStats (ver
-- SubmitReviewUseCase / UpdateReviewUseCase) — mitigación de brigading con
-- tickets comprados pero nunca canjeados.
--
-- Backfill: las reseñas existentes se marcan TICKET_VERIFIED si su ticket ya
-- estaba USED en el momento de esta migración; el resto queda UNVERIFIED.
-- ─────────────────────────────────────────────────────────────────────────────

ALTER TABLE reviews
    ADD COLUMN attendance_verification VARCHAR(20) NOT NULL DEFAULT 'UNVERIFIED';

UPDATE reviews r
SET attendance_verification = 'TICKET_VERIFIED'
FROM tickets t
WHERE r.ticket_id = t.id
  AND t.status = 'USED';

ALTER TABLE reviews
    ADD CONSTRAINT chk_reviews_attendance_verification
    CHECK (attendance_verification IN ('TICKET_VERIFIED', 'UNVERIFIED'));
