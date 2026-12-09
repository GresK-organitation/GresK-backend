-- ─────────────────────────────────────────────────────────────────────────────
-- V59: collaborative setlists
--
-- Un setlist por evento (event_id UNIQUE), en modo "proponer + votar" para el
-- MVP: sin reordenación manual — el orden que ve el usuario se calcula en
-- memoria a partir de los upvotes (Setlist.getSongsRankedByUpvotes()).
--
-- setlist_song_upvotes es la tabla de votos: nunca se borra una canción
-- propuesta por otro usuario, así que un troll no puede vaciar la lista —
-- solo pierde relevancia si nadie la vota.
-- ─────────────────────────────────────────────────────────────────────────────

CREATE TABLE setlists (
    id         UUID        NOT NULL,
    event_id   UUID        NOT NULL,
    status     VARCHAR(10) NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT pk_setlists         PRIMARY KEY (id),
    CONSTRAINT uq_setlists_event   UNIQUE (event_id),
    CONSTRAINT fk_setlists_event   FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE RESTRICT,
    CONSTRAINT chk_setlists_status CHECK (status IN ('DRAFT', 'CONFIRMED'))
);

CREATE TABLE setlist_songs (
    id                UUID         NOT NULL,
    setlist_id        UUID         NOT NULL,
    artist            VARCHAR(120) NOT NULL,
    track             VARCHAR(160) NOT NULL,
    spotify_track_id  VARCHAR(64),
    proposed_by       UUID         NOT NULL,
    position          INTEGER      NOT NULL,

    CONSTRAINT pk_setlist_songs         PRIMARY KEY (id),
    CONSTRAINT fk_setlist_songs_setlist FOREIGN KEY (setlist_id)  REFERENCES setlists (id) ON DELETE CASCADE,
    CONSTRAINT fk_setlist_songs_user    FOREIGN KEY (proposed_by) REFERENCES users    (id) ON DELETE RESTRICT
);

CREATE INDEX idx_setlist_songs_setlist_id ON setlist_songs (setlist_id);

CREATE TABLE setlist_song_upvotes (
    song_id UUID NOT NULL,
    user_id UUID NOT NULL,

    CONSTRAINT pk_setlist_song_upvotes PRIMARY KEY (song_id, user_id),
    CONSTRAINT fk_song_upvotes_song    FOREIGN KEY (song_id) REFERENCES setlist_songs (id) ON DELETE CASCADE,
    CONSTRAINT fk_song_upvotes_user    FOREIGN KEY (user_id) REFERENCES users         (id) ON DELETE CASCADE
);

CREATE INDEX idx_setlist_song_upvotes_song_id ON setlist_song_upvotes (song_id);
