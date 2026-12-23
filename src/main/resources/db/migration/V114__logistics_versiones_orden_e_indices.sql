-- Dos cambios a la vez sobre lo mismo: el segundo recibe un 409 en lugar de pisar al primero.
ALTER TABLE tours ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE travel_parties ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE itineraries ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE rooming_lists ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE crew_members ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- El orden en que se escribieron las cosas no se guardaba, y cambiaba solo al editar. Lo que ya hay se queda en el que tenga ahora.
ALTER TABLE tour_emergency_contacts ADD COLUMN position INTEGER NOT NULL DEFAULT 0;
ALTER TABLE tour_points_of_interest ADD COLUMN position INTEGER NOT NULL DEFAULT 0;
ALTER TABLE travel_party_members ADD COLUMN position INTEGER NOT NULL DEFAULT 0;
ALTER TABLE travel_party_member_needs ADD COLUMN position INTEGER NOT NULL DEFAULT 0;
ALTER TABLE rooming_list_allotments ADD COLUMN position INTEGER NOT NULL DEFAULT 0;
ALTER TABLE room_assignments ADD COLUMN position INTEGER NOT NULL DEFAULT 0;

UPDATE tour_emergency_contacts t SET position = o.n
FROM (SELECT ctid AS fila, row_number() OVER (PARTITION BY tour_id ORDER BY ctid) - 1 AS n FROM tour_emergency_contacts) o WHERE o.fila = t.ctid;
UPDATE tour_points_of_interest t SET position = o.n
FROM (SELECT ctid AS fila, row_number() OVER (PARTITION BY tour_id ORDER BY ctid) - 1 AS n FROM tour_points_of_interest) o WHERE o.fila = t.ctid;
UPDATE travel_party_members t SET position = o.n
FROM (SELECT ctid AS fila, row_number() OVER (PARTITION BY travel_party_id ORDER BY ctid) - 1 AS n FROM travel_party_members) o WHERE o.fila = t.ctid;
UPDATE travel_party_member_needs t SET position = o.n
FROM (SELECT ctid AS fila, row_number() OVER (PARTITION BY member_id ORDER BY ctid) - 1 AS n FROM travel_party_member_needs) o WHERE o.fila = t.ctid;
UPDATE rooming_list_allotments t SET position = o.n
FROM (SELECT ctid AS fila, row_number() OVER (PARTITION BY rooming_list_id ORDER BY ctid) - 1 AS n FROM rooming_list_allotments) o WHERE o.fila = t.ctid;
UPDATE room_assignments t SET position = o.n
FROM (SELECT ctid AS fila, row_number() OVER (PARTITION BY rooming_list_id ORDER BY ctid) - 1 AS n FROM room_assignments) o WHERE o.fila = t.ctid;

-- Los listados salen ordenados, y a grupos, itinerarios y hoteles se llega siempre por su id o por el de su gira.
CREATE INDEX idx_tours_promoter_start ON tours (promoter_id, start_date DESC, id DESC);
CREATE INDEX idx_crew_members_promoter_name ON crew_members (promoter_id, name, id);
CREATE INDEX idx_rooming_lists_tour_check_in ON rooming_lists (tour_id, check_in_date, id);
DROP INDEX idx_tours_promoter;
DROP INDEX idx_crew_members_promoter;
DROP INDEX idx_crew_members_active;
DROP INDEX idx_rooming_lists_tour;
DROP INDEX idx_itinerary_segments_departure;
