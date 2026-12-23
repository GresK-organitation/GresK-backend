-- Dos cambios a la vez sobre el mismo rider, checklist o aviso: el segundo recibe un 409 en lugar de pisar al primero.
-- technical_riders ya tenía una columna version que valía siempre 1 y que nadie usaba: ahora es la del bloqueo optimista.
ALTER TABLE technical_riders ALTER COLUMN version TYPE BIGINT, ALTER COLUMN version SET DEFAULT 0;
ALTER TABLE event_rider_checklists ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE rider_alerts ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- El orden en que se añadieron las cosas no se guardaba, y cambiaba solo al editar. Lo que ya hay se queda en el que tenga ahora.
ALTER TABLE technical_rider_line_items ADD COLUMN position INTEGER NOT NULL DEFAULT 0;
ALTER TABLE checklist_entries ADD COLUMN position INTEGER NOT NULL DEFAULT 0;
ALTER TABLE rider_staff ADD COLUMN position INTEGER NOT NULL DEFAULT 0;

UPDATE technical_rider_line_items i SET position = o.n
FROM (SELECT id, row_number() OVER (PARTITION BY rider_id ORDER BY ctid) - 1 AS n FROM technical_rider_line_items) o WHERE o.id = i.id;
UPDATE checklist_entries e SET position = o.n
FROM (SELECT entry_id, row_number() OVER (PARTITION BY checklist_id ORDER BY ctid) - 1 AS n FROM checklist_entries) o WHERE o.entry_id = e.entry_id;
UPDATE rider_staff s SET position = o.n
FROM (SELECT ctid AS fila, row_number() OVER (PARTITION BY rider_id ORDER BY ctid) - 1 AS n FROM rider_staff) o WHERE o.fila = s.ctid;

-- Una duración negativa no significa nada, y ya no se acepta.
UPDATE technical_riders SET sound_check_duration_minutes = NULL WHERE sound_check_duration_minutes < 0;

CREATE INDEX idx_riders_promoter_updated ON technical_riders (promoter_id, updated_at DESC, id DESC);
CREATE INDEX idx_riders_artist_updated ON technical_riders (artist_id, updated_at DESC, id DESC);
CREATE INDEX idx_rider_alerts_event ON rider_alerts (event_id);
CREATE INDEX idx_rider_alerts_rider ON rider_alerts (rider_id);
DROP INDEX idx_riders_promoter_id;
DROP INDEX idx_riders_artist_id;
DROP INDEX idx_checklists_event_id;
DROP INDEX idx_checklists_alert_candidates;
