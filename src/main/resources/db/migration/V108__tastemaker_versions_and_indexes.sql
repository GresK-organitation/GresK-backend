-- Bloqueo optimista en los perfiles y las recomendaciones. Los seguidores y las atribuciones no cambian: no lo necesitan.
ALTER TABLE tastemaker_profiles ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE recommendations     ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- La vista con la que un creador gestiona todas sus recomendaciones.
CREATE INDEX idx_recommendations_tastemaker_latest ON recommendations (tastemaker_id, created_at DESC);

-- Los seguidores de un creador y los creadores que sigue una persona, lo último primero.
CREATE INDEX idx_tastemaker_followers_tastemaker_latest ON tastemaker_followers (tastemaker_id, followed_at DESC);
CREATE INDEX idx_tastemaker_followers_user_latest       ON tastemaker_followers (user_id, followed_at DESC);
DROP INDEX idx_tastemaker_followers_tastemaker_id;
DROP INDEX idx_tastemaker_followers_user_id;
