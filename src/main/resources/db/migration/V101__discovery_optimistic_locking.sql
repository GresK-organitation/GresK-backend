-- Bloqueo optimista en las tablas de discovery que cambian después de crearse.
ALTER TABLE artist_discovery_profile ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE artist_demand_signals    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE user_artist_discovery    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- Cuándo se dio el voto por última vez: el tope diario cuenta también los que se han retirado después.
ALTER TABLE artist_demand_signals ADD COLUMN raised_at TIMESTAMPTZ;
UPDATE artist_demand_signals SET raised_at = CASE WHEN status = 'ACTIVE' THEN COALESCE(updated_at, first_raised_at) ELSE first_raised_at END;
ALTER TABLE artist_demand_signals ALTER COLUMN raised_at SET DEFAULT now(), ALTER COLUMN raised_at SET NOT NULL;
CREATE INDEX idx_demand_signals_user ON artist_demand_signals (user_id, raised_at);

-- Sobra: la restricción única (artist_id, user_id) ya sirve para buscar por artista.
DROP INDEX idx_demand_signals_artist;
