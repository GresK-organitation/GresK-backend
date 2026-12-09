-- ─────────────────────────────────────────────────────────────────────────
-- V54: venues deja de tener un promotor "dueño" — pasa a ser el catálogo
-- global de la plataforma (ver plan de recintos). owner_id se conserva como
-- trazabilidad de quién dio de alta el recinto, ya sin implicar propiedad.
-- Se añade external_place_id para deduplicar altas contra Google Places.
-- ─────────────────────────────────────────────────────────────────────────

ALTER TABLE venues DROP CONSTRAINT fk_venues_owner;
DROP INDEX IF EXISTS idx_venues_owner_id;

ALTER TABLE venues RENAME COLUMN owner_id TO created_by_promoter_id;
ALTER TABLE venues ALTER COLUMN created_by_promoter_id DROP NOT NULL;
ALTER TABLE venues ADD CONSTRAINT fk_venues_created_by
    FOREIGN KEY (created_by_promoter_id) REFERENCES promoters (id) ON DELETE SET NULL;

ALTER TABLE venues ADD COLUMN external_place_id VARCHAR(255);
CREATE UNIQUE INDEX uq_venues_external_place_id ON venues (external_place_id)
    WHERE external_place_id IS NOT NULL;
