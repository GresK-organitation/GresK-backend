-- Precio realmente pagado por cada entrada. Antes los ingresos se calculaban con el
-- precio ACTUAL del evento, así que cualquier rebaja falseaba lo ya cobrado.
ALTER TABLE tickets ADD COLUMN IF NOT EXISTS price_paid NUMERIC(10,2);

-- Las entradas anteriores no guardaron su precio: se asume el original del evento.
UPDATE tickets t
SET    price_paid = e.amount
FROM   events e
WHERE  e.id = t.event_id
  AND  t.price_paid IS NULL;

-- Descuento decidido por la promotora. Amplía el flash deal:
--   flash_deal_price            precio exacto rebajado (NULL = calcular con el porcentaje)
--   flash_deal_hours_threshold  NULL = empieza ya, o al abrir la venta si sigue en borrador
--   flash_deal_duration_hours   NULL = dura hasta que la promotora lo quite
--   flash_deal_ends_at          fin calculado al activarse
ALTER TABLE events ADD COLUMN IF NOT EXISTS flash_deal_price          NUMERIC(10,2);
ALTER TABLE events ADD COLUMN IF NOT EXISTS flash_deal_duration_hours INTEGER;
ALTER TABLE events ADD COLUMN IF NOT EXISTS flash_deal_ends_at        TIMESTAMPTZ;

CREATE INDEX IF NOT EXISTS idx_events_discount_ends_at
    ON events (flash_deal_ends_at)
    WHERE flash_deal_applied = true AND flash_deal_ends_at IS NOT NULL;
