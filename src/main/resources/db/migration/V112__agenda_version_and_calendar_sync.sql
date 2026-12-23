-- Dos cambios a la vez sobre la misma entrada o la misma cuenta: el segundo recibe un 409 en lugar de pisar al primero.
ALTER TABLE agenda_entries ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE calendar_sync_accounts ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- Los siete días de la semana escritos enteros ocupan 56 caracteres.
ALTER TABLE agenda_entries ALTER COLUMN recurrence_by_day TYPE VARCHAR(70);

-- Hasta cuándo está reservada la cuenta por la sincronización en marcha.
ALTER TABLE calendar_sync_accounts ADD COLUMN syncing_until TIMESTAMPTZ;

-- Volver a conectar después de un fallo creaba otra cuenta. Ahora las que fallaron se siguen intentando: solo la última de cada proveedor.
UPDATE calendar_sync_accounts old SET status = 'DISCONNECTED'
WHERE old.status IN ('ERROR', 'TOKEN_EXPIRED')
  AND EXISTS (SELECT 1 FROM calendar_sync_accounts newer
              WHERE newer.promoter_id = old.promoter_id AND newer.provider = old.provider
                AND (newer.created_at, newer.id) > (old.created_at, old.id));

CREATE INDEX idx_calendar_sync_promoter ON calendar_sync_accounts (promoter_id, provider);
