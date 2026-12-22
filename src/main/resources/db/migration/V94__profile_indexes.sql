-- Estos cuatro repiten el índice de una restricción UNIQUE sobre la misma columna: solo encarecen las escrituras.
DROP INDEX IF EXISTS idx_accounts_email;
DROP INDEX IF EXISTS idx_users_email;
DROP INDEX IF EXISTS idx_users_account_id;
DROP INDEX IF EXISTS idx_promoters_account_id;

-- Demanda de una ciudad en el panel de la promotora: los índices de la tabla empiezan todos por artista o por fan.
CREATE INDEX idx_demand_signals_city_active ON artist_demand_signals (city_slug, artist_id) WHERE status = 'ACTIVE';
