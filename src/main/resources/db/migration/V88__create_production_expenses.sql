-- ─────────────────────────────────────────────────────────────────────────
-- V88: registro único de gastos de una producción (pestaña "Gastos" de la ficha).
--
-- Cuelga de shows, no del evento público: se puede usar desde el borrador.
--   · Gasto normal     → contract_id NULL; sus importes viven en esta tabla.
--   · Caché de artista → sale en vivo de contracts + settlements + payment_installments. Aquí solo hay
--                        fila (id = contract_id) cuando la promotora añade IVA, retención o IBAN.
--   · Importes sin IVA; vat_rate y withholding_rate en %.
--   · budget_percentage → previsto como % de la taquilla (SGAE, comisión de ticketing…).
--
-- Copia los cost_lines y supplier_invoices existentes. Esas tablas se conservan como respaldo.
-- ─────────────────────────────────────────────────────────────────────────
CREATE TABLE production_expenses (
    id                  UUID          NOT NULL,
    promoter_id         UUID          NOT NULL,
    show_id             UUID          NOT NULL,
    contract_id         UUID,

    category            VARCHAR(30)   NOT NULL,
    beneficiary         VARCHAR(255)  NOT NULL,
    concept             VARCHAR(500),

    budget_amount       NUMERIC(12,2),
    budget_percentage   NUMERIC(5,2),
    actual_amount       NUMERIC(12,2),
    vat_rate            NUMERIC(8,4),
    withholding_rate    NUMERIC(8,4),

    due_date            DATE,
    status              VARCHAR(20)   NOT NULL,
    note                VARCHAR(500),
    invoice_number      VARCHAR(100),
    iban                VARCHAR(34),

    document_key        VARCHAR(500),
    document_name       VARCHAR(300),
    email_attachment_id UUID,

    paid_date           DATE,
    payment_method      VARCHAR(50),

    created_at          TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_production_expenses            PRIMARY KEY (id),
    CONSTRAINT fk_production_expenses_promoter   FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE RESTRICT,
    CONSTRAINT fk_production_expenses_show       FOREIGN KEY (show_id)     REFERENCES shows (id) ON DELETE CASCADE,
    CONSTRAINT fk_production_expenses_contract   FOREIGN KEY (contract_id) REFERENCES contracts (id) ON DELETE CASCADE,
    CONSTRAINT fk_production_expenses_attachment FOREIGN KEY (email_attachment_id) REFERENCES email_attachments (id) ON DELETE SET NULL,
    CONSTRAINT chk_production_expenses_contract  CHECK (contract_id IS NULL OR contract_id = id),
    CONSTRAINT chk_production_expenses_status    CHECK (status IN ('MISSING', 'REVIEW', 'APPROVED', 'PAID')),
    CONSTRAINT chk_production_expenses_category  CHECK (category IN
        ('ARTIST_FEE', 'VENUE_RENTAL', 'PRODUCTION', 'INSURANCE', 'VAT_TAX',
         'SGAE_ROYALTIES', 'TICKETING_COMMISSION', 'BAR_PERCENTAGE', 'OTHER'))
);

CREATE INDEX idx_production_expenses_show     ON production_expenses (show_id);
CREATE INDEX idx_production_expenses_promoter ON production_expenses (promoter_id, status);

INSERT INTO production_expenses (id, promoter_id, show_id, category, beneficiary, concept,
                                 budget_amount, budget_percentage, actual_amount, vat_rate, withholding_rate,
                                 due_date, status, note, invoice_number)
SELECT gen_random_uuid(), p.promoter_id, s.id, c.subcategory,
       COALESCE(NULLIF(TRIM(si.supplier_name), ''), NULLIF(TRIM(LEFT(c.description, 255)), ''), 'Sin nombre'),
       c.description,
       CASE WHEN si.id IS NULL OR si.id = (SELECT x.id FROM supplier_invoices x
                                            WHERE x.linked_cost_line_id = c.id ORDER BY x.issue_date NULLS LAST, x.id LIMIT 1)
            THEN c.budgeted_amount END,
       CASE WHEN si.id IS NULL OR si.id = (SELECT x.id FROM supplier_invoices x
                                            WHERE x.linked_cost_line_id = c.id ORDER BY x.issue_date NULLS LAST, x.id LIMIT 1)
            THEN c.variable_percentage END,
       si.amount,
       -- Las facturas guardaban la cuota, no el tipo: 336,63 sobre 1.603,07 es un 21 %, no un 20,9997 %.
       CASE WHEN si.amount > 0 THEN
            CASE WHEN ABS(si.amount * ROUND(si.tax_amount * 100 / si.amount) / 100 - si.tax_amount) <= 0.02
                 THEN ROUND(si.tax_amount * 100 / si.amount)
                 ELSE ROUND(si.tax_amount * 100 / si.amount, 4) END END,
       NULL,
       si.due_date,
       CASE si.status WHEN 'PAID' THEN 'PAID' WHEN 'VALIDATED' THEN 'APPROVED'
                      WHEN 'PENDING_REVIEW' THEN 'REVIEW' WHEN 'DISPUTED' THEN 'REVIEW' ELSE 'MISSING' END,
       CASE WHEN si.status = 'DISPUTED' THEN LEFT('En disputa' || COALESCE(': ' || si.dispute_reason, ''), 500) END,
       si.supplier_invoice_number
  FROM cost_lines c
  JOIN event_financial_plans p ON p.id = c.plan_id
  JOIN shows s                 ON s.linked_marketplace_event_id = p.linked_event_id AND s.promoter_id = p.promoter_id
  LEFT JOIN supplier_invoices si ON si.linked_cost_line_id = c.id
 -- El caché de un artista con contrato ya sale del contrato: copiarlo lo contaría dos veces.
 WHERE NOT (c.subcategory = 'ARTIST_FEE' AND EXISTS (
            SELECT 1 FROM contracts k
             WHERE k.promoter_id = p.promoter_id AND k.type = 'PERFORMANCE' AND k.fee_amount IS NOT NULL
               AND k.status NOT IN ('CANCELLED', 'VOIDED')
               AND (k.show_id = s.id OR (k.show_id IS NULL AND k.linked_event_id = p.linked_event_id))));
