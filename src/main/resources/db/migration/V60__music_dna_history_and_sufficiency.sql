-- ADN Musical: nivel de confianza de datos + histórico append-only de
-- snapshots (para poder mostrar evolución temporal, hoy user_music_dna
-- se sobreescribe en cada recálculo y no guarda pasado).

ALTER TABLE user_music_dna
    ADD COLUMN data_sufficiency VARCHAR(20) NOT NULL DEFAULT 'ESTABLISHED';

CREATE TABLE user_music_dna_history (
    id                    UUID          NOT NULL,
    user_id               UUID          NOT NULL,

    intensidad_score      DECIMAL(4,2)  NOT NULL,
    intensidad_label      VARCHAR(30)   NOT NULL,

    diversidad_score      DECIMAL(4,2)  NOT NULL,
    diversidad_label      VARCHAR(30)   NOT NULL,

    criticidad_score      DECIMAL(4,2)  NOT NULL,
    criticidad_label      VARCHAR(30)   NOT NULL,

    localismo_score       DECIMAL(4,2)  NOT NULL,
    localismo_label       VARCHAR(30)   NOT NULL,

    antiguedad_score      DECIMAL(4,2)  NOT NULL,
    antiguedad_label      VARCHAR(30)   NOT NULL,

    autenticidad_score    DECIMAL(4,2)  NOT NULL,
    autenticidad_label    VARCHAR(30)   NOT NULL,

    data_sufficiency      VARCHAR(20)   NOT NULL,
    summary_phrase        VARCHAR(200)  NOT NULL,
    calculated_at         TIMESTAMPTZ   NOT NULL,

    CONSTRAINT pk_user_music_dna_history PRIMARY KEY (id),
    CONSTRAINT fk_user_music_dna_history_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX idx_user_music_dna_history_user_calculated
    ON user_music_dna_history (user_id, calculated_at DESC);
