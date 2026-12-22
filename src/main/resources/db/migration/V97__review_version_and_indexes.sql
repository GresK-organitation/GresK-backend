-- Bloqueo optimista: dos ediciones a la vez de la misma reseña no pueden contar las dos en la media del evento.
ALTER TABLE reviews ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- Las listas se piden por páginas y de la más reciente a la más antigua: el índice lleva también la fecha.
DROP INDEX IF EXISTS idx_reviews_user_id;
DROP INDEX IF EXISTS idx_reviews_event_id;
CREATE INDEX idx_reviews_user_created  ON reviews (user_id, created_at DESC);
CREATE INDEX idx_reviews_event_created ON reviews (event_id, created_at DESC);

-- La clave primaria (review_id, user_id) ya sirve para buscar por reseña; por persona no había índice.
DROP INDEX IF EXISTS idx_review_likes_review_id;
CREATE INDEX idx_review_likes_user_id ON review_likes (user_id);
