-- Bloqueo optimista en las tablas de discovery que cambian después de crearse.
ALTER TABLE artist_discovery_profile ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE artist_demand_signals    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE user_artist_discovery    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- El tope diario de votos cuenta los de una persona; además, la clave ajena a users no tenía índice.
CREATE INDEX idx_demand_signals_user ON artist_demand_signals (user_id, updated_at);

-- Sobra: la restricción única (artist_id, user_id) ya sirve para buscar por artista.
DROP INDEX idx_demand_signals_artist;
