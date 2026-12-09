-- events.genre (un único valor) se sustituye por event_genres (multivaluado).
-- El backfill va antes del DROP COLUMN para no perder datos existentes.

CREATE TABLE event_genres (
    event_id UUID        NOT NULL REFERENCES events (id) ON DELETE CASCADE,
    genre    VARCHAR(20) NOT NULL,
    PRIMARY KEY (event_id, genre),
    CONSTRAINT chk_event_genres_genre CHECK (genre IN (
        'ROCK', 'POP', 'TECHNO', 'REGGAETON', 'HIP_HOP', 'HOUSE',
        'INDIE', 'METAL', 'TRAP', 'JAZZ', 'CLASSICAL', 'FLAMENCO',
        'R_AND_B', 'PUNK', 'LATIN_JAZZ', 'ELECTRONIC', 'SURPRISE'
    ))
);

CREATE INDEX idx_event_genres_genre ON event_genres (genre);

INSERT INTO event_genres (event_id, genre)
SELECT id, genre FROM events WHERE genre IS NOT NULL;

ALTER TABLE events DROP COLUMN genre;
