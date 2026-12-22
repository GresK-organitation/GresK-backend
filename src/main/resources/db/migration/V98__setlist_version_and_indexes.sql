-- Bloqueo optimista, como red de seguridad: proponer, votar y confirmar ya bloquean el setlist.
ALTER TABLE setlists      ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE setlist_songs ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

CREATE INDEX idx_setlist_songs_proposed_by    ON setlist_songs (proposed_by);
CREATE INDEX idx_setlist_song_upvotes_user_id ON setlist_song_upvotes (user_id);

-- La clave primaria (song_id, user_id) ya sirve para buscar por canción.
DROP INDEX IF EXISTS idx_setlist_song_upvotes_song_id;
