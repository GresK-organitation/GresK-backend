-- ─────────────────────────────────────────────────────────────────────────
-- V57: las columnas de dirección de events pasan a ser el snapshot congelado
-- del recinto elegido en el catálogo global (mismo motivo que VenueBooking en
-- shows): un evento se anuncia con meses de antelación y no debe cambiar de
-- dirección si el recinto se edita después. Se renombran, no se borran -- no
-- se pierde ningún dato de producción.
-- ─────────────────────────────────────────────────────────────────────────

ALTER TABLE events RENAME COLUMN venue     TO venue_name_snapshot;
ALTER TABLE events RENAME COLUMN street    TO venue_street_snapshot;
ALTER TABLE events RENAME COLUMN city      TO venue_city_snapshot;
ALTER TABLE events RENAME COLUMN country   TO venue_country_snapshot;
ALTER TABLE events RENAME COLUMN latitude  TO venue_latitude_snapshot;
ALTER TABLE events RENAME COLUMN longitude TO venue_longitude_snapshot;

DROP INDEX IF EXISTS idx_events_city_date;
CREATE INDEX idx_events_city_date ON events (venue_city_snapshot, event_date);
