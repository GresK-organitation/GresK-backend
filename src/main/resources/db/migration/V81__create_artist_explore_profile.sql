-- V81: cómo se presenta un artista en Explora.
-- Tabla aparte (no columnas en `artists`) para no tocar el agregado del CRM.
-- Sin fila = artista visible: los existentes siguen apareciendo hasta que su promotora los oculte.
CREATE TABLE artist_explore_profile (
    artist_id    UUID         NOT NULL,
    visible      BOOLEAN      NOT NULL DEFAULT true,
    city         VARCHAR(100),
    style_tags   VARCHAR(120),   -- hasta 3 etiquetas libres separadas por comas
    sounds_like  VARCHAR(130),   -- hasta 2 referencias separadas por comas
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_artist_explore_profile PRIMARY KEY (artist_id),
    CONSTRAINT fk_artist_explore_profile_artist FOREIGN KEY (artist_id) REFERENCES artists (id) ON DELETE CASCADE
);
