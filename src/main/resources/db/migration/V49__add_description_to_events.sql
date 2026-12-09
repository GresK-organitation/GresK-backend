-- ─────────────────────────────────────────────────────────────────────────
-- V49: añade description a events
--
-- El frontend ya enviaba "description" en la ficha de venta pública del
-- Event (CompleteListingCard / UpdateEventPayload) sin que el campo
-- existiera en el dominio ni en la tabla — PUT /api/v1/events/{id} devolvía
-- 404 porque el endpoint tampoco existía. Esta migración, junto con el
-- nuevo UpdateEventUseCase y PUT /api/v1/events/{id}, cierra ese hueco.
-- ─────────────────────────────────────────────────────────────────────────

ALTER TABLE events ADD COLUMN description TEXT;
