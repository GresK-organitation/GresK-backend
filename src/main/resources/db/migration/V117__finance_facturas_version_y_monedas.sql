-- Dos cambios a la vez sobre lo mismo: el segundo recibe un 409 en lugar de pisar al primero.
ALTER TABLE event_financial_plans ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE settlement_agreements ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE settlements           ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE payment_installments  ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE invoices              ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE supplier_invoices     ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- Los costes van en el orden en que se añadieron, que no se guardaba.
ALTER TABLE cost_lines ADD COLUMN position INTEGER NOT NULL DEFAULT 0;
UPDATE cost_lines t SET position = o.n
FROM (SELECT id, row_number() OVER (PARTITION BY plan_id ORDER BY ctid) - 1 AS n FROM cost_lines) o WHERE o.id = t.id;

-- La moneda era texto libre. Lo que no es un código ISO pasa a euros, la única con la que trabaja la app.
UPDATE cost_lines SET currency = 'EUR' WHERE budgeted_amount IS NOT NULL AND (currency IS NULL OR upper(currency) !~ '^[A-Z]{3}$');
UPDATE cost_lines SET currency = NULL WHERE budgeted_amount IS NULL;
UPDATE cost_lines SET currency = upper(currency) WHERE currency <> upper(currency);
UPDATE settlement_agreements SET currency = CASE WHEN upper(currency) ~ '^[A-Z]{3}$' THEN upper(currency) ELSE 'EUR' END WHERE currency !~ '^[A-Z]{3}$';
UPDATE settlements           SET currency = CASE WHEN upper(currency) ~ '^[A-Z]{3}$' THEN upper(currency) ELSE 'EUR' END WHERE currency !~ '^[A-Z]{3}$';
UPDATE payment_installments  SET currency = CASE WHEN upper(currency) ~ '^[A-Z]{3}$' THEN upper(currency) ELSE 'EUR' END WHERE currency !~ '^[A-Z]{3}$';
UPDATE supplier_invoices     SET currency = CASE WHEN upper(currency) ~ '^[A-Z]{3}$' THEN upper(currency) ELSE 'EUR' END WHERE currency !~ '^[A-Z]{3}$';
ALTER TABLE cost_lines            ADD CONSTRAINT chk_cost_lines_currency CHECK ((budgeted_amount IS NULL) = (currency IS NULL) AND currency ~ '^[A-Z]{3}$');
ALTER TABLE settlement_agreements ADD CONSTRAINT chk_settlement_agreements_currency CHECK (currency ~ '^[A-Z]{3}$');
ALTER TABLE settlements           ADD CONSTRAINT chk_settlements_currency CHECK (currency ~ '^[A-Z]{3}$');
ALTER TABLE payment_installments  ADD CONSTRAINT chk_payment_installments_currency CHECK (currency ~ '^[A-Z]{3}$');
ALTER TABLE supplier_invoices     ADD CONSTRAINT chk_supplier_invoices_currency CHECK (currency ~ '^[A-Z]{3}$');

-- Una liquidación siempre dice cuánta comisión se ha descontado, aunque sea cero. El caché más el porcentaje puede pasar de 12 cifras.
UPDATE settlements SET ticketing_commission_deducted = 0 WHERE ticketing_commission_deducted IS NULL;
ALTER TABLE settlements ALTER COLUMN ticketing_commission_deducted SET NOT NULL;
ALTER TABLE settlements ALTER COLUMN artist_payable_amount TYPE NUMERIC(14,2);

-- Un acuerdo no puede tener dos borradores a la vez. Si los hay, vale el último.
UPDATE settlements s SET status = 'VOIDED'
WHERE s.status = 'DRAFT' AND EXISTS (SELECT 1 FROM settlements o WHERE o.settlement_agreement_id = s.settlement_agreement_id AND o.status = 'DRAFT'
                                       AND (o.calculated_at, o.id) > (s.calculated_at, s.id));
CREATE UNIQUE INDEX uq_settlements_draft_agreement ON settlements (settlement_agreement_id) WHERE status = 'DRAFT';
DROP INDEX idx_settlements_promoter;
CREATE INDEX idx_settlements_promoter ON settlements (promoter_id, calculated_at DESC);

-- Todos los plazos cuelgan de su contrato: los saldos antiguos solo lo hacían de la liquidación y no salían en el calendario de pagos.
UPDATE payment_installments pi SET linked_contract_id = a.linked_contract_id
FROM settlements s JOIN settlement_agreements a ON a.id = s.settlement_agreement_id
WHERE s.id = pi.linked_settlement_id AND pi.linked_contract_id IS NULL;
ALTER TABLE payment_installments ALTER COLUMN linked_contract_id SET NOT NULL;
ALTER TABLE payment_installments DROP CONSTRAINT chk_payment_installments_link;
DROP INDEX idx_payment_installments_contract;
CREATE INDEX idx_payment_installments_contract ON payment_installments (linked_contract_id, due_date);

-- AD_HOC no lo creaba nadie.
UPDATE payment_installments SET purpose = 'BALANCE' WHERE purpose = 'AD_HOC';
ALTER TABLE payment_installments DROP CONSTRAINT chk_payment_installments_purpose;
ALTER TABLE payment_installments ADD CONSTRAINT chk_payment_installments_purpose CHECK (purpose IN ('DEPOSIT','BALANCE'));

-- La desviación se comparaba con el IVA incluido, así que casi todas las facturas parecían pasarse del presupuesto.
ALTER TABLE supplier_invoices ALTER COLUMN total TYPE NUMERIC(14,2);
ALTER TABLE supplier_invoices ALTER COLUMN deviation_percentage TYPE NUMERIC(20,2);
UPDATE supplier_invoices SET deviation_percentage = round((amount - budgeted_amount_snapshot) * 100 / budgeted_amount_snapshot, 2)
WHERE budgeted_amount_snapshot > 0;
UPDATE supplier_invoices si SET deviation_exceeds_threshold = abs(si.deviation_percentage) > p.deviation_threshold_percentage
FROM event_financial_plans p WHERE p.linked_event_id = si.linked_event_id AND si.deviation_percentage IS NOT NULL;

-- Quién emite la factura, como era ese día. Las anteriores se quedan sin esos datos: no se guardaron.
ALTER TABLE invoices
    ADD COLUMN issuer_name    VARCHAR(255),
    ADD COLUMN issuer_tax_id  VARCHAR(50),
    ADD COLUMN issuer_address VARCHAR(500),
    ADD COLUMN issuer_country VARCHAR(2),
    ADD COLUMN issuer_email   VARCHAR(255),
    ADD COLUMN rectified_invoice_id     UUID,
    ADD COLUMN rectified_invoice_number VARCHAR(30),
    ADD COLUMN rectified_issue_date     DATE,
    ADD COLUMN rectification_reason     VARCHAR(500),
    ADD CONSTRAINT fk_invoices_rectified FOREIGN KEY (rectified_invoice_id) REFERENCES invoices(id) ON DELETE RESTRICT,
    ADD CONSTRAINT chk_invoices_rectification CHECK (rectified_invoice_id IS NULL OR (rectified_invoice_number IS NOT NULL AND rectification_reason IS NOT NULL));
CREATE UNIQUE INDEX uq_invoices_rectified ON invoices (rectified_invoice_id) WHERE rectified_invoice_id IS NOT NULL;

-- Una factura nace emitida: no hay borradores. El PDF se genera al pedirlo y nunca se guardaba.
UPDATE invoices SET status = 'ISSUED' WHERE status = 'DRAFT';
UPDATE invoices SET currency = CASE WHEN upper(currency) ~ '^[A-Z]{3}$' THEN upper(currency) ELSE 'EUR' END WHERE currency !~ '^[A-Z]{3}$';
ALTER TABLE invoices ALTER COLUMN status DROP DEFAULT;
ALTER TABLE invoices DROP CONSTRAINT chk_invoices_status;
ALTER TABLE invoices ADD CONSTRAINT chk_invoices_status CHECK (status IN ('ISSUED','PAID','CANCELLED'));
ALTER TABLE invoices ADD CONSTRAINT chk_invoices_currency CHECK (currency ~ '^[A-Z]{3}$');
ALTER TABLE invoices DROP COLUMN pdf_asset_id;
DROP INDEX idx_invoices_event;
CREATE INDEX idx_invoices_event ON invoices (linked_event_id, issue_date DESC);

-- Por dónde va cada serie. Sigue después de los números que ya existen.
CREATE TABLE invoice_counters (
    promoter_id     UUID        NOT NULL,
    series          VARCHAR(20) NOT NULL,
    year            INTEGER     NOT NULL,
    last_number     INTEGER     NOT NULL DEFAULT 0,
    last_issue_date DATE,
    CONSTRAINT pk_invoice_counters          PRIMARY KEY (promoter_id, series, year),
    CONSTRAINT fk_invoice_counters_promoter FOREIGN KEY (promoter_id) REFERENCES promoters(id) ON DELETE RESTRICT,
    CONSTRAINT chk_invoice_counters_series  CHECK (series IN ('SALES','RECTIFYING')),
    CONSTRAINT chk_invoice_counters_number  CHECK (last_number >= 0)
);
-- Antes se podían emitir facturas con fecha futura: esas no impiden seguir facturando hoy.
INSERT INTO invoice_counters (promoter_id, series, year, last_number, last_issue_date)
SELECT promoter_id, 'SALES', n.year, max(n.number), max(LEAST(issue_date, CURRENT_DATE)) FILTER (WHERE extract(YEAR FROM issue_date) = n.year)
FROM invoices, LATERAL (SELECT substring(invoice_number FROM '^INV-(\d{4})-\d{1,9}$')::int AS year, substring(invoice_number FROM '^INV-\d{4}-(\d{1,9})$')::int AS number) n
WHERE n.number IS NOT NULL
GROUP BY promoter_id, n.year;

-- Una factura emitida no se modifica: se rectifica con otra (RD 1619/2012, art. 15). Solo cambia si está cobrada.
CREATE FUNCTION forbid_issued_invoice_changes() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF to_jsonb(NEW) - 'status' - 'version' IS DISTINCT FROM to_jsonb(OLD) - 'status' - 'version' THEN
        RAISE EXCEPTION 'La factura % ya está emitida y no se puede modificar', OLD.invoice_number USING ERRCODE = 'integrity_constraint_violation';
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER trg_invoices_immutable BEFORE UPDATE ON invoices FOR EACH ROW EXECUTE FUNCTION forbid_issued_invoice_changes();
