-- Bloqueo optimista en lo que cambia. Las insignias y los canjes se escriben una vez: no lo necesitan.
ALTER TABLE digital_passports    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE passport_stamps      ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE early_access_configs ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- Los sellos de una persona, el último primero.
CREATE INDEX idx_passport_stamps_user_latest ON passport_stamps (user_id, status, issued_at DESC);
DROP INDEX idx_passport_stamps_user_status;
