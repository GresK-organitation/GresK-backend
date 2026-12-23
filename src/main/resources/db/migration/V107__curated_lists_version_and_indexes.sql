-- Bloqueo optimista de una lista con todos sus elementos. list_followers solo se añade y se quita: no lo necesita.
ALTER TABLE curated_lists ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- Mis listas y las que se descubren, de la más nueva a la más antigua.
CREATE INDEX idx_curated_lists_owner_latest  ON curated_lists (owner_id, created_at DESC);
CREATE INDEX idx_curated_lists_public_latest ON curated_lists (created_at DESC) WHERE visibility = 'PUBLIC';
DROP INDEX idx_curated_lists_owner_id;
DROP INDEX idx_curated_lists_visibility;

-- Los seguidores de una lista y las listas que sigue una persona, lo último primero.
CREATE INDEX idx_list_followers_list_latest ON list_followers (list_id, followed_at DESC);
CREATE INDEX idx_list_followers_user_latest ON list_followers (user_id, followed_at DESC);
DROP INDEX idx_list_followers_list_id;
DROP INDEX idx_list_followers_user_id;
DROP INDEX idx_curated_list_items_list_id;   -- lo cubre uq_curated_list_items_pos
