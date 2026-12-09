-- V71: momento en que se escaneó la entrada en puerta.
-- NULL para entradas no usadas y para las usadas antes de esta migración (hora desconocida).
ALTER TABLE tickets ADD COLUMN IF NOT EXISTS used_at TIMESTAMPTZ;

CREATE INDEX IF NOT EXISTS idx_tickets_event_used_at ON tickets (event_id, used_at) WHERE used_at IS NOT NULL;
