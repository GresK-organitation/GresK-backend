-- Bloqueo optimista: red de seguridad por si algún cambio de estado de una entrada olvida bloquear la fila.
ALTER TABLE tickets ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
