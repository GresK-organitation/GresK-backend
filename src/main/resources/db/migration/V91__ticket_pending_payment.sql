-- Compra en tres pasos: la entrada nace en PENDING_PAYMENT, sin QR, y pasa a PURCHASED al cobrar.
ALTER TABLE tickets DROP CONSTRAINT chk_tickets_status;
ALTER TABLE tickets ADD CONSTRAINT chk_tickets_status
    CHECK (status IN ('PENDING_PAYMENT', 'PURCHASED', 'USED', 'CANCELLED'));

ALTER TABLE tickets ALTER COLUMN qr_code DROP NOT NULL;
ALTER TABLE tickets ADD CONSTRAINT chk_tickets_qr_when_sold
    CHECK (qr_code IS NOT NULL OR status IN ('PENDING_PAYMENT', 'CANCELLED'));

-- Una entrada por persona y evento, sin contar las canceladas: si el pago falla se puede volver a comprar.
ALTER TABLE tickets DROP CONSTRAINT uq_tickets_user_event;
CREATE UNIQUE INDEX uq_tickets_user_event ON tickets (user_id, event_id) WHERE status <> 'CANCELLED';

-- Job que cancela los pagos sin terminar.
CREATE INDEX idx_tickets_pending_payment ON tickets (purchased_at) WHERE status = 'PENDING_PAYMENT';

-- El QR se generaba con un id distinto al de la entrada, así que ninguna comprada en la app se podía escanear.
UPDATE tickets SET qr_code = id::text WHERE qr_code <> id::text;
