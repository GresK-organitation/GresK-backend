-- El porcentaje del artista se calcula sobre la taquilla que diga su contrato, por defecto sin IVA ni comisión de venta, y la liquidación
-- guarda el IVA descontado. Las que ya existen conservan sus importes: se calcularon sin descontarlo.
ALTER TABLE settlement_agreements ADD COLUMN percentage_base VARCHAR(30) NOT NULL DEFAULT 'NET_BOX_OFFICE';
ALTER TABLE settlement_agreements ADD CONSTRAINT ck_settlement_agreements_percentage_base
    CHECK (percentage_base IN ('NET_BOX_OFFICE', 'BOX_OFFICE_WITHOUT_VAT', 'GROSS_BOX_OFFICE'));

ALTER TABLE settlements ADD COLUMN ticket_vat_rate NUMERIC(5, 2) NOT NULL DEFAULT 0;
ALTER TABLE settlements ADD COLUMN vat_deducted NUMERIC(12, 2) NOT NULL DEFAULT 0;
ALTER TABLE settlements ADD CONSTRAINT ck_settlements_ticket_vat_rate CHECK (ticket_vat_rate BETWEEN 0 AND 100);
ALTER TABLE settlements ADD CONSTRAINT ck_settlements_vat_deducted CHECK (vat_deducted >= 0);

COMMENT ON COLUMN settlements.ticket_vat_rate IS 'El IVA de la entrada al calcularla, en %; cero en las anteriores a guardarlo.';
COMMENT ON COLUMN settlements.vat_deducted IS 'El IVA quitado de la taquilla antes de repartirla.';
