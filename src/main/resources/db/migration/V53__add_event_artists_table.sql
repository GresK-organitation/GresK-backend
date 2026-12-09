-- events.artist_id (un único artista) se sustituye por event_artists (lineup ordenado).
-- El backfill va antes del DROP COLUMN para no perder datos existentes; el artista
-- existente pasa a ser position 0 (cabeza de cartel) del nuevo lineup.

CREATE TABLE event_artists (
    event_id  UUID    NOT NULL REFERENCES events  (id) ON DELETE CASCADE,
    position  INTEGER NOT NULL,
    artist_id UUID    NOT NULL REFERENCES artists (id) ON DELETE CASCADE,
    PRIMARY KEY (event_id, position)
);

CREATE INDEX idx_event_artists_artist_id ON event_artists (artist_id);

INSERT INTO event_artists (event_id, position, artist_id)
SELECT id, 0, artist_id FROM events WHERE artist_id IS NOT NULL;

ALTER TABLE events DROP COLUMN artist_id;
