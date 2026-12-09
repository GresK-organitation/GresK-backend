-- Carta exportable del ADN Musical: imagen generada a partir de un
-- snapshot concreto, accesible públicamente vía share_token (opaco, no
-- derivable del user_id) para compartir fuera de la app (Instagram
-- Stories, etc.) sin filtrar el usuario real.

CREATE TABLE music_dna_card (
    id                        UUID          NOT NULL,
    user_id                   UUID          NOT NULL,
    share_token               VARCHAR(64)   NOT NULL,
    image_asset_id            VARCHAR(255)  NOT NULL,
    summary_phrase            VARCHAR(200)  NOT NULL,
    source_dna_calculated_at  TIMESTAMPTZ   NOT NULL,
    created_at                TIMESTAMPTZ   NOT NULL,

    CONSTRAINT pk_music_dna_card PRIMARY KEY (id),
    CONSTRAINT uq_music_dna_card_share_token UNIQUE (share_token),
    CONSTRAINT fk_music_dna_card_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX idx_music_dna_card_user_id ON music_dna_card (user_id);

CREATE TABLE music_dna_card_share_event (
    id         UUID          NOT NULL,
    card_id    UUID          NOT NULL,
    channel    VARCHAR(50)   NOT NULL,
    shared_at  TIMESTAMPTZ   NOT NULL,

    CONSTRAINT pk_music_dna_card_share_event PRIMARY KEY (id),
    CONSTRAINT fk_music_dna_card_share_event_card FOREIGN KEY (card_id) REFERENCES music_dna_card (id) ON DELETE CASCADE
);

CREATE INDEX idx_music_dna_card_share_event_card_id ON music_dna_card_share_event (card_id);
