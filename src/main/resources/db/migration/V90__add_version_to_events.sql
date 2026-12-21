-- Bloqueo optimista: dos ediciones simultáneas del mismo evento ya no se pisan. La reserva de
-- plazas también sube la versión, así que un guardado con datos antiguos falla en vez de
-- devolver plazas ya vendidas.
ALTER TABLE events ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
