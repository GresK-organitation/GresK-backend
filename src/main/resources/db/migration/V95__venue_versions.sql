-- Bloqueo optimista: si dos personas editan a la vez la misma ficha, la segunda recibe un 409 en vez de pisar a la primera.
ALTER TABLE venues ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE promoter_venue_profiles ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- La restricción UNIQUE (promoter_id, venue_id) ya sirve para buscar por promotora; por sala no había índice.
DROP INDEX IF EXISTS idx_pvp_promoter_id;
CREATE INDEX idx_pvp_venue_id ON promoter_venue_profiles (venue_id);
