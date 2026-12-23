-- Bloqueo optimista de las producciones. La bitácora solo se añade: no lo necesita.
ALTER TABLE shows ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- Las producciones de una promotora, la más reciente primero, y la de un evento.
CREATE INDEX idx_shows_promoter_latest ON shows (promoter_id, created_at DESC);
CREATE INDEX idx_shows_linked_event    ON shows (linked_marketplace_event_id);
DROP INDEX idx_shows_promoter_id;

-- Nadie busca por estado sin más: las opciones caducadas ya tienen su índice parcial.
DROP INDEX idx_shows_status;
