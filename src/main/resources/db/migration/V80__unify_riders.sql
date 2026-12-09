-- Rider unificado: un solo rider con apartado técnico y de hospitalidad.
--
-- La hospitalidad más reciente de cada artista se une a su rider técnico más reciente. Las demás
-- (o las de artistas sin rider técnico) pasan a ser riders propios, conservando su id. Los ítems
-- mantienen su id, así que cotizaciones y referencias siguen apuntando a lo mismo.
-- Las tablas hospitality_* se dejan sin tocar como respaldo; se borrarán en una migración posterior.

ALTER TABLE technical_riders
    ADD COLUMN hospitality_notes TEXT,
    ADD COLUMN archived          BOOLEAN NOT NULL DEFAULT false;

CREATE TEMPORARY TABLE rider_merge ON COMMIT DROP AS
SELECT ranked.id AS hospitality_id,
       CASE WHEN ranked.position = 1 THEN
           (SELECT t.id FROM technical_riders t
             WHERE t.artist_id = ranked.artist_id AND t.promoter_id = ranked.promoter_id
             ORDER BY t.updated_at DESC, t.id LIMIT 1)
       END AS technical_id
FROM (SELECT h.id, h.artist_id, h.promoter_id,
             row_number() OVER (PARTITION BY h.artist_id, h.promoter_id ORDER BY h.updated_at DESC, h.id) AS position
      FROM hospitality_riders h) ranked;

UPDATE technical_riders t
   SET hospitality_notes = h.additional_notes
  FROM rider_merge m
  JOIN hospitality_riders h ON h.id = m.hospitality_id
 WHERE t.id = m.technical_id;

INSERT INTO technical_riders (id, artist_id, promoter_id, name, status, version, has_drum_riser,
                              hospitality_notes, created_at, updated_at)
SELECT h.id, h.artist_id, h.promoter_id,
       CASE WHEN EXISTS (SELECT 1 FROM technical_riders t
                          WHERE t.artist_id = h.artist_id AND t.promoter_id = h.promoter_id)
            THEN left(h.name, 240) || ' (hospitalidad)' ELSE h.name END,
       h.status, h.version, false, h.additional_notes, h.created_at, h.updated_at
  FROM hospitality_riders h
  JOIN rider_merge m ON m.hospitality_id = h.id
 WHERE m.technical_id IS NULL;

INSERT INTO technical_rider_line_items (id, rider_id, category, description, quantity, required, attributes,
       fulfillment_source, equiv_requested_spec, equiv_proposed_alternative, equiv_status, equiv_proposed_by,
       equiv_notes, equiv_proposed_at, equiv_decided_at, notes)
SELECT i.id, COALESCE(m.technical_id, m.hospitality_id), i.category, i.description, i.quantity, i.required,
       i.attributes, i.fulfillment_source, i.equiv_requested_spec, i.equiv_proposed_alternative, i.equiv_status,
       i.equiv_proposed_by, i.equiv_notes, i.equiv_proposed_at, i.equiv_decided_at, i.notes
  FROM hospitality_rider_line_items i
  JOIN rider_merge m ON m.hospitality_id = i.rider_id;

UPDATE quote_lines q
   SET rider_id = m.technical_id
  FROM rider_merge m
 WHERE q.rider_type = 'HOSPITALITY' AND q.rider_id = m.hospitality_id AND m.technical_id IS NOT NULL;

-- El checklist recuerda de qué ítem salió cada línea, para poder actualizarlo sin perder confirmaciones.
ALTER TABLE checklist_entries
    ADD COLUMN item_id  UUID,
    ADD COLUMN quantity INTEGER NOT NULL DEFAULT 1;

UPDATE checklist_entries e
   SET item_id = i.id, quantity = i.quantity
  FROM event_rider_checklists c, technical_rider_line_items i
 WHERE c.id = e.checklist_id AND i.rider_id = c.rider_id
   AND i.category = e.category AND i.description = e.description;
