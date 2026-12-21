-- Hasta ahora el perfil dev usaba ddl-auto: update y Hibernate cambiaba por su cuenta el tipo
-- de estas columnas, así que una base de datos de desarrollo y una recién migrada no coincidían.
-- Con ddl-auto: validate tienen que cuadrar: se llevan todas al tipo que usan las entidades.
-- Solo amplía tipos (no pierde datos) y, donde ya se habían cambiado, no hace nada.

ALTER TABLE artist_demand_signals    ALTER COLUMN country_code       TYPE VARCHAR(2);
ALTER TABLE geo_cities               ALTER COLUMN country_code       TYPE VARCHAR(2);

ALTER TABLE artist_discovery_profile ALTER COLUMN spotify_popularity TYPE INTEGER;
ALTER TABLE artist_metrics_snapshot  ALTER COLUMN spotify_popularity TYPE INTEGER;

ALTER TABLE journal_entry_media
    ALTER COLUMN display_order    TYPE INTEGER,
    ALTER COLUMN duration_seconds TYPE INTEGER;

ALTER TABLE reviews
    ALTER COLUMN overall_rating  TYPE INTEGER,
    ALTER COLUMN artist_rating   TYPE INTEGER,
    ALTER COLUMN sound_rating    TYPE INTEGER,
    ALTER COLUMN ambience_rating TYPE INTEGER,
    ALTER COLUMN venue_rating    TYPE INTEGER,
    ALTER COLUMN setlist_rating  TYPE INTEGER,
    ALTER COLUMN points_awarded  TYPE INTEGER;

ALTER TABLE events
    ALTER COLUMN avg_overall_rating  TYPE DOUBLE PRECISION,
    ALTER COLUMN avg_artist_rating   TYPE DOUBLE PRECISION,
    ALTER COLUMN avg_sound_rating    TYPE DOUBLE PRECISION,
    ALTER COLUMN avg_ambience_rating TYPE DOUBLE PRECISION,
    ALTER COLUMN avg_venue_rating    TYPE DOUBLE PRECISION,
    ALTER COLUMN avg_setlist_rating  TYPE DOUBLE PRECISION;
