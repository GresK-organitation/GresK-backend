-- El IVA que lleva dentro el precio de la entrada, para calcular la taquilla sin él. Los conciertos que ya existen llevan el 10 %.
ALTER TABLE events ADD COLUMN ticket_vat_rate NUMERIC(5, 2) NOT NULL DEFAULT 10;

ALTER TABLE events ADD CONSTRAINT ck_events_ticket_vat_rate CHECK (ticket_vat_rate BETWEEN 0 AND 100);

COMMENT ON COLUMN events.ticket_vat_rate IS 'En %. El precio publicado ya lo incluye.';
