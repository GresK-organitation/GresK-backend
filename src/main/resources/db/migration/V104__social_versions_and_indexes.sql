-- Bloqueo optimista en las tablas de social que cambian. user_follows solo se crea y se borra: no lo necesita.
ALTER TABLE follow_requests       ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE user_privacy_settings ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- Las listas van de lo más reciente a lo más antiguo. Cada índice nuevo cubre lo que hacía el anterior.
CREATE INDEX idx_user_follows_followee_latest ON user_follows (followee_id, followed_at DESC);
CREATE INDEX idx_user_follows_follower_latest ON user_follows (follower_id, followed_at DESC);
DROP INDEX idx_user_follows_followee;

CREATE INDEX idx_follow_requests_pending_latest ON follow_requests (target_id, created_at DESC) WHERE status = 'PENDING';
DROP INDEX idx_follow_requests_target_pending;
