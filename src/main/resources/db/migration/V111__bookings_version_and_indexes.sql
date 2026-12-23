-- Dos cambios a la vez sobre la misma reserva: el segundo recibe un 409 en lugar de pisar al primero.
ALTER TABLE bookings ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- La gira de un artista y sus choques de exclusividad se buscan siempre dentro de una promotora.
CREATE INDEX idx_bookings_artist_promoter ON bookings (artist_id, promoter_id, event_date);
DROP INDEX idx_bookings_artist;

-- El job que caduca opciones solo filtra por la fecha: el estado ya está en la condición del índice.
CREATE INDEX idx_bookings_hold_expiry ON bookings (hold_expires_at) WHERE status IN ('HOLD_1', 'HOLD_2');
DROP INDEX idx_bookings_expirable;
