-- Al cancelar un concierto sus entradas se cancelan y las pagadas quedan por devolver.
ALTER TABLE tickets ADD COLUMN refund_due_at TIMESTAMPTZ;

ALTER TABLE tickets ADD CONSTRAINT ck_tickets_refund_when_cancelled CHECK (refund_due_at IS NULL OR status = 'CANCELLED');

CREATE INDEX idx_tickets_refund_due ON tickets (refund_due_at) WHERE refund_due_at IS NOT NULL;

COMMENT ON COLUMN tickets.refund_due_at IS 'Desde cuándo hay que devolver el importe; NULL si no hay nada que devolver.';
