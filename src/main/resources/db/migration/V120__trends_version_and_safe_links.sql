-- Dos cambios a la vez sobre lo mismo: el segundo recibe un 409 en lugar de pisar al primero.
ALTER TABLE feed_sources ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE chronicles   ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- Hasta ahora se guardaba el enlace tal como venía en el feed. Lo que no es una web (javascript:, rutas sueltas...) deja de verse.
UPDATE chronicles SET status = 'HIDDEN' WHERE status = 'PUBLISHED' AND link !~* '^https?://';

-- Una fecha en el futuro dejaba la crónica arriba del todo hasta que llegara ese día.
UPDATE chronicles SET original_published_at = ingested_at WHERE original_published_at IS NULL OR original_published_at > ingested_at;
ALTER TABLE chronicles ALTER COLUMN original_published_at SET NOT NULL;

-- Las clasificaciones por periodo buscan los conciertos por fecha, sin ningún otro filtro que ayude.
CREATE INDEX idx_events_event_date ON events (event_date);
