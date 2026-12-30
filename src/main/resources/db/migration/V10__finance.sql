-- Finanzas: presupuesto, liquidaciones, pagos, facturas y gastos de producción.

-- ── Presupuesto (finance) ───────────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE event_financial_plans (
    id                             UUID          NOT NULL,
    promoter_id                    UUID          NOT NULL,
    linked_event_id                UUID          NOT NULL,
    deviation_threshold_percentage NUMERIC(5, 2) NOT NULL DEFAULT 10,
    version                        BIGINT        NOT NULL DEFAULT 0,
    created_at                     TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at                     TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_event_financial_plans PRIMARY KEY (id),
    CONSTRAINT uq_event_financial_plans_event UNIQUE (linked_event_id),
    CONSTRAINT fk_event_financial_plans_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE RESTRICT,
    CONSTRAINT ck_event_financial_plans_deviation_threshold_percentage CHECK (deviation_threshold_percentage BETWEEN 0 AND 100)
);

CREATE INDEX idx_event_financial_plans_promoter ON event_financial_plans (promoter_id);

COMMENT ON TABLE event_financial_plans IS 'Presupuesto de un concierto.';

CREATE TABLE cost_lines (
    id                  UUID           NOT NULL,
    plan_id             UUID           NOT NULL,
    category            VARCHAR(20)    NOT NULL,
    subcategory         VARCHAR(30)    NOT NULL,
    description         VARCHAR(500),
    budgeted_amount     NUMERIC(12, 2),
    variable_percentage NUMERIC(5, 2),
    currency            VARCHAR(3)     DEFAULT 'EUR',
    position            INTEGER        NOT NULL DEFAULT 0,

    CONSTRAINT pk_cost_lines PRIMARY KEY (id),
    CONSTRAINT fk_cost_lines_plan FOREIGN KEY (plan_id) REFERENCES event_financial_plans (id) ON DELETE CASCADE,
    CONSTRAINT ck_cost_lines_category CHECK (category IN ('FIXED', 'VARIABLE')),
    CONSTRAINT ck_cost_lines_subcategory CHECK (subcategory IN (
        'ARTIST_FEE', 'VENUE_RENTAL', 'PRODUCTION', 'INSURANCE', 'VAT_TAX', 'SGAE_ROYALTIES', 'TICKETING_COMMISSION',
        'BAR_PERCENTAGE', 'OTHER')),
    CONSTRAINT ck_cost_lines_amount_or_percentage CHECK (budgeted_amount IS NOT NULL OR variable_percentage IS NOT NULL),
    CONSTRAINT ck_cost_lines_currency CHECK ((budgeted_amount IS NULL) = (currency IS NULL) AND currency ~ '^[A-Z]{3}$'),
    CONSTRAINT ck_cost_lines_variable_percentage CHECK (variable_percentage BETWEEN 0 AND 100),
    CONSTRAINT ck_cost_lines_budgeted_amount CHECK (budgeted_amount >= 0)
);

CREATE INDEX idx_cost_lines_plan ON cost_lines (plan_id);

COMMENT ON TABLE cost_lines IS 'Costes previstos, fijos o en porcentaje.';

-- ── Liquidaciones y pagos (finance) ─────────────────────────────────────────────────────────────────────────────────

CREATE TABLE settlement_agreements (
    id                           UUID           NOT NULL,
    promoter_id                  UUID           NOT NULL,
    linked_contract_id           UUID           NOT NULL,
    linked_event_id              UUID           NOT NULL,
    deal_type                    VARCHAR(30)    NOT NULL,
    guaranteed_amount            NUMERIC(12, 2),
    artist_percentage            NUMERIC(5, 2),
    revenue_threshold            NUMERIC(12, 2),
    currency                     VARCHAR(3)     NOT NULL DEFAULT 'EUR',
    contract_fee_snapshot        NUMERIC(12, 2),
    artist_name_snapshot         VARCHAR(255),
    artist_tax_id_snapshot       VARCHAR(50),
    artist_country_snapshot      VARCHAR(2),
    artist_tax_resident_snapshot BOOLEAN        NOT NULL DEFAULT TRUE,
    snapshotted_at               TIMESTAMPTZ    NOT NULL,
    status                       VARCHAR(20)    NOT NULL DEFAULT 'ACTIVE',
    version                      BIGINT         NOT NULL DEFAULT 0,

    CONSTRAINT pk_settlement_agreements PRIMARY KEY (id),
    CONSTRAINT fk_settlement_agreements_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE RESTRICT,
    CONSTRAINT ck_settlement_agreements_deal_type CHECK (deal_type IN (
        'FLAT_FEE', 'VERSUS', 'DOOR_SPLIT', 'GUARANTEED_MIN_PLUS_PERCENTAGE')),
    CONSTRAINT ck_settlement_agreements_status CHECK (status IN ('ACTIVE', 'VOIDED')),
    CONSTRAINT ck_settlement_agreements_currency CHECK (currency ~ '^[A-Z]{3}$'),
    CONSTRAINT ck_settlement_agreements_artist_percentage CHECK (artist_percentage BETWEEN 0 AND 100),
    CONSTRAINT ck_settlement_agreements_guaranteed_amount CHECK (guaranteed_amount >= 0),
    CONSTRAINT ck_settlement_agreements_revenue_threshold CHECK (revenue_threshold >= 0),
    CONSTRAINT ck_settlement_agreements_contract_fee_snapshot CHECK (contract_fee_snapshot >= 0)
);

CREATE INDEX idx_settlement_agreements_promoter ON settlement_agreements (promoter_id);
CREATE UNIQUE INDEX uq_settlement_agreements_active_contract ON settlement_agreements (linked_contract_id) WHERE status = 'ACTIVE';

COMMENT ON TABLE settlement_agreements IS 'Lo pactado con el artista, copiado del contrato al liquidar.';

CREATE TABLE settlements (
    id                            UUID           NOT NULL,
    settlement_agreement_id       UUID           NOT NULL,
    linked_event_id               UUID           NOT NULL,
    promoter_id                   UUID           NOT NULL,
    status                        VARCHAR(20)    NOT NULL DEFAULT 'DRAFT',
    deal_type                     VARCHAR(30)    NOT NULL,
    currency                      VARCHAR(3)     NOT NULL DEFAULT 'EUR',
    gross_box_office              NUMERIC(12, 2) NOT NULL,
    net_box_office                NUMERIC(12, 2) NOT NULL,
    ticketing_commission_deducted NUMERIC(12, 2) NOT NULL,
    guaranteed_component          NUMERIC(12, 2),
    percentage_component          NUMERIC(12, 2),
    artist_payable_amount         NUMERIC(14, 2) NOT NULL,
    calculated_at                 TIMESTAMPTZ    NOT NULL,
    approved_at                   TIMESTAMPTZ,
    version                       BIGINT         NOT NULL DEFAULT 0,

    CONSTRAINT pk_settlements PRIMARY KEY (id),
    CONSTRAINT fk_settlements_settlement_agreement FOREIGN KEY (settlement_agreement_id) REFERENCES settlement_agreements (id) ON DELETE RESTRICT,
    CONSTRAINT fk_settlements_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE RESTRICT,
    CONSTRAINT ck_settlements_status CHECK (status IN ('DRAFT', 'APPROVED', 'PAID', 'VOIDED')),
    CONSTRAINT ck_settlements_deal_type CHECK (deal_type IN (
        'FLAT_FEE', 'VERSUS', 'DOOR_SPLIT', 'GUARANTEED_MIN_PLUS_PERCENTAGE')),
    CONSTRAINT ck_settlements_currency CHECK (currency ~ '^[A-Z]{3}$'),
    CONSTRAINT ck_settlements_gross_box_office CHECK (gross_box_office >= 0),
    CONSTRAINT ck_settlements_net_box_office CHECK (net_box_office >= 0),
    CONSTRAINT ck_settlements_ticketing_commission_deducted CHECK (ticketing_commission_deducted >= 0),
    CONSTRAINT ck_settlements_guaranteed_component CHECK (guaranteed_component >= 0),
    CONSTRAINT ck_settlements_percentage_component CHECK (percentage_component >= 0),
    CONSTRAINT ck_settlements_artist_payable_amount CHECK (artist_payable_amount >= 0)
);

CREATE INDEX idx_settlements_agreement ON settlements (settlement_agreement_id);
CREATE INDEX idx_settlements_promoter ON settlements (promoter_id, calculated_at DESC);
CREATE UNIQUE INDEX uq_settlements_draft_agreement ON settlements (settlement_agreement_id) WHERE status = 'DRAFT';

COMMENT ON TABLE settlements IS 'Liquidaciones de taquilla con el artista.';

CREATE TABLE payment_installments (
    id                   UUID           NOT NULL,
    promoter_id          UUID           NOT NULL,
    purpose              VARCHAR(20)    NOT NULL,
    linked_contract_id   UUID           NOT NULL,
    linked_settlement_id UUID,
    amount               NUMERIC(12, 2) NOT NULL,
    currency             VARCHAR(3)     NOT NULL DEFAULT 'EUR',
    description          VARCHAR(500),
    due_date             DATE           NOT NULL,
    status               VARCHAR(20)    NOT NULL DEFAULT 'PENDING',
    paid_date            DATE,
    payment_method       VARCHAR(50),
    wht_kind             VARCHAR(30),
    wht_rate_percentage  NUMERIC(5, 2),
    wht_tax_base         NUMERIC(12, 2),
    wht_withheld_amount  NUMERIC(12, 2),
    wht_exemption_reason VARCHAR(255),
    version              BIGINT         NOT NULL DEFAULT 0,

    CONSTRAINT pk_payment_installments PRIMARY KEY (id),
    CONSTRAINT fk_payment_installments_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE RESTRICT,
    CONSTRAINT fk_payment_installments_linked_settlement FOREIGN KEY (linked_settlement_id) REFERENCES settlements (id) ON DELETE RESTRICT,
    CONSTRAINT ck_payment_installments_purpose CHECK (purpose IN ('DEPOSIT', 'BALANCE')),
    CONSTRAINT ck_payment_installments_status CHECK (status IN ('PENDING', 'PAID', 'CANCELLED')),
    CONSTRAINT ck_payment_installments_wht_kind CHECK (wht_kind IN (
        'NONE', 'IRPF_DOMESTIC', 'IRNR_NON_RESIDENT', 'EU_REVERSE_CHARGE')),
    CONSTRAINT ck_payment_installments_currency CHECK (currency ~ '^[A-Z]{3}$'),
    CONSTRAINT ck_payment_installments_wht_rate_percentage CHECK (wht_rate_percentage BETWEEN 0 AND 100),
    CONSTRAINT ck_payment_installments_amount CHECK (amount >= 0),
    CONSTRAINT ck_payment_installments_wht_tax_base CHECK (wht_tax_base >= 0),
    CONSTRAINT ck_payment_installments_wht_withheld_amount CHECK (wht_withheld_amount >= 0)
);

CREATE INDEX idx_payment_installments_contract ON payment_installments (linked_contract_id, due_date);
CREATE INDEX idx_payment_installments_due ON payment_installments (due_date) WHERE status = 'PENDING';
CREATE INDEX idx_payment_installments_promoter_status ON payment_installments (promoter_id, status);
CREATE INDEX idx_payment_installments_settlement ON payment_installments (linked_settlement_id) WHERE linked_settlement_id IS NOT NULL;

COMMENT ON TABLE payment_installments IS 'Pagos al artista: anticipos y saldos, con su retención.';

-- ── Facturas (finance) ──────────────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE invoices (
    id                       UUID           NOT NULL,
    promoter_id              UUID           NOT NULL,
    linked_event_id          UUID           NOT NULL,
    invoice_number           VARCHAR(30)    NOT NULL,
    recipient_name           VARCHAR(255),
    recipient_tax_id         VARCHAR(50),
    recipient_address        VARCHAR(500),
    recipient_country        VARCHAR(2),
    recipient_email          VARCHAR(255),
    lines                    JSONB          NOT NULL DEFAULT '[]',
    subtotal                 NUMERIC(12, 2) NOT NULL,
    tax_amount               NUMERIC(12, 2) NOT NULL,
    total                    NUMERIC(12, 2) NOT NULL,
    currency                 VARCHAR(3)     NOT NULL DEFAULT 'EUR',
    status                   VARCHAR(20)    NOT NULL,
    issue_date               DATE,
    due_date                 DATE,
    issuer_name              VARCHAR(255),
    issuer_tax_id            VARCHAR(50),
    issuer_address           VARCHAR(500),
    issuer_country           VARCHAR(2),
    issuer_email             VARCHAR(255),
    rectified_invoice_id     UUID,
    rectified_invoice_number VARCHAR(30),
    rectified_issue_date     DATE,
    rectification_reason     VARCHAR(500),
    version                  BIGINT         NOT NULL DEFAULT 0,

    CONSTRAINT pk_invoices PRIMARY KEY (id),
    CONSTRAINT uq_invoices_promoter_number UNIQUE (promoter_id, invoice_number),
    CONSTRAINT fk_invoices_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE RESTRICT,
    CONSTRAINT fk_invoices_rectified_invoice FOREIGN KEY (rectified_invoice_id) REFERENCES invoices (id) ON DELETE RESTRICT,
    CONSTRAINT ck_invoices_status CHECK (status IN ('ISSUED', 'PAID', 'CANCELLED')),
    CONSTRAINT ck_invoices_currency CHECK (currency ~ '^[A-Z]{3}$'),
    CONSTRAINT ck_invoices_rectification CHECK (rectified_invoice_id IS NULL OR (rectified_invoice_number IS NOT NULL AND rectification_reason IS NOT NULL))
);

CREATE INDEX idx_invoices_event ON invoices (linked_event_id, issue_date DESC);
CREATE UNIQUE INDEX uq_invoices_rectified ON invoices (rectified_invoice_id) WHERE rectified_invoice_id IS NOT NULL;

COMMENT ON TABLE invoices IS 'Facturas emitidas. No se modifican: se anulan con una rectificativa, y un disparador lo garantiza.';

CREATE FUNCTION forbid_issued_invoice_changes() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF to_jsonb(NEW) - 'status' - 'version' IS DISTINCT FROM to_jsonb(OLD) - 'status' - 'version' THEN
        RAISE EXCEPTION 'La factura % ya está emitida y no se puede modificar', OLD.invoice_number USING ERRCODE = 'integrity_constraint_violation';
    END IF;
    RETURN NEW;
END $$;

CREATE TRIGGER trg_invoices_immutable
    BEFORE UPDATE ON invoices
    FOR EACH ROW EXECUTE FUNCTION forbid_issued_invoice_changes();

CREATE TABLE invoice_counters (
    promoter_id     UUID        NOT NULL,
    series          VARCHAR(20) NOT NULL,
    year            INTEGER     NOT NULL,
    last_number     INTEGER     NOT NULL DEFAULT 0,
    last_issue_date DATE,

    CONSTRAINT pk_invoice_counters PRIMARY KEY (promoter_id, series, year),
    CONSTRAINT fk_invoice_counters_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE RESTRICT,
    CONSTRAINT ck_invoice_counters_series CHECK (series IN ('SALES', 'RECTIFYING')),
    CONSTRAINT ck_invoice_counters_last_number CHECK (last_number >= 0)
);

COMMENT ON TABLE invoice_counters IS 'Última factura de cada serie y año de una promotora, para que la numeración sea correlativa.';

CREATE TABLE supplier_invoices (
    id                          UUID           NOT NULL,
    promoter_id                 UUID           NOT NULL,
    linked_event_id             UUID           NOT NULL,
    linked_cost_line_id         UUID           NOT NULL,
    supplier_name               VARCHAR(255),
    supplier_tax_id             VARCHAR(50),
    supplier_address            VARCHAR(500),
    supplier_country            VARCHAR(2),
    supplier_email              VARCHAR(255),
    supplier_invoice_number     VARCHAR(100),
    amount                      NUMERIC(12, 2) NOT NULL,
    tax_amount                  NUMERIC(12, 2) NOT NULL,
    total                       NUMERIC(14, 2) NOT NULL,
    currency                    VARCHAR(3)     NOT NULL DEFAULT 'EUR',
    issue_date                  DATE,
    due_date                    DATE,
    budgeted_amount_snapshot    NUMERIC(12, 2),
    deviation_percentage        NUMERIC(20, 2),
    deviation_exceeds_threshold BOOLEAN        NOT NULL DEFAULT FALSE,
    status                      VARCHAR(20)    NOT NULL DEFAULT 'PENDING_REVIEW',
    dispute_reason              VARCHAR(500),
    version                     BIGINT         NOT NULL DEFAULT 0,

    CONSTRAINT pk_supplier_invoices PRIMARY KEY (id),
    CONSTRAINT fk_supplier_invoices_linked_cost_line FOREIGN KEY (linked_cost_line_id) REFERENCES cost_lines (id) ON DELETE RESTRICT,
    CONSTRAINT fk_supplier_invoices_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE RESTRICT,
    CONSTRAINT ck_supplier_invoices_status CHECK (status IN ('PENDING_REVIEW', 'VALIDATED', 'DISPUTED', 'PAID')),
    CONSTRAINT ck_supplier_invoices_currency CHECK (currency ~ '^[A-Z]{3}$'),
    CONSTRAINT ck_supplier_invoices_amount CHECK (amount >= 0),
    CONSTRAINT ck_supplier_invoices_tax_amount CHECK (tax_amount >= 0),
    CONSTRAINT ck_supplier_invoices_total CHECK (total >= 0),
    CONSTRAINT ck_supplier_invoices_budgeted_amount_snapshot CHECK (budgeted_amount_snapshot >= 0)
);

CREATE INDEX idx_supplier_invoices_cost_line ON supplier_invoices (linked_cost_line_id);
CREATE INDEX idx_supplier_invoices_deviation ON supplier_invoices (linked_event_id) WHERE deviation_exceeds_threshold;
CREATE INDEX idx_supplier_invoices_event ON supplier_invoices (linked_event_id);
CREATE INDEX idx_supplier_invoices_promoter ON supplier_invoices (promoter_id);

COMMENT ON TABLE supplier_invoices IS 'Facturas recibidas y su desviación respecto al presupuesto.';

-- ── Gastos de producción (expense) ──────────────────────────────────────────────────────────────────────────────────

CREATE TABLE production_expenses (
    id                  UUID           NOT NULL,
    promoter_id         UUID           NOT NULL,
    show_id             UUID           NOT NULL,
    contract_id         UUID,
    category            VARCHAR(30)    NOT NULL,
    beneficiary         VARCHAR(255)   NOT NULL,
    concept             VARCHAR(500),
    budget_amount       NUMERIC(12, 2),
    budget_percentage   NUMERIC(5, 2),
    actual_amount       NUMERIC(12, 2),
    vat_rate            NUMERIC(8, 4),
    withholding_rate    NUMERIC(8, 4),
    due_date            DATE,
    status              VARCHAR(20)    NOT NULL,
    note                VARCHAR(500),
    invoice_number      VARCHAR(100),
    iban                VARCHAR(34),
    document_key        VARCHAR(500),
    document_name       VARCHAR(300),
    email_attachment_id UUID,
    paid_date           DATE,
    payment_method      VARCHAR(50),
    version             BIGINT         NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_production_expenses PRIMARY KEY (id),
    CONSTRAINT fk_production_expenses_email_attachment FOREIGN KEY (email_attachment_id) REFERENCES email_attachments (id) ON DELETE SET NULL,
    CONSTRAINT fk_production_expenses_contract FOREIGN KEY (contract_id) REFERENCES contracts (id) ON DELETE CASCADE,
    CONSTRAINT fk_production_expenses_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE RESTRICT,
    CONSTRAINT fk_production_expenses_show FOREIGN KEY (show_id) REFERENCES shows (id) ON DELETE CASCADE,
    CONSTRAINT ck_production_expenses_category CHECK (category IN (
        'ARTIST_FEE', 'VENUE_RENTAL', 'PRODUCTION', 'INSURANCE', 'VAT_TAX', 'SGAE_ROYALTIES', 'TICKETING_COMMISSION',
        'BAR_PERCENTAGE', 'OTHER')),
    CONSTRAINT ck_production_expenses_status CHECK (status IN ('MISSING', 'REVIEW', 'APPROVED', 'PAID')),
    CONSTRAINT ck_production_expenses_contract_is_its_id CHECK (contract_id IS NULL OR contract_id = id),
    CONSTRAINT ck_production_expenses_budget_percentage CHECK (budget_percentage BETWEEN 0 AND 100),
    CONSTRAINT ck_production_expenses_vat_rate CHECK (vat_rate BETWEEN 0 AND 100),
    CONSTRAINT ck_production_expenses_withholding_rate CHECK (withholding_rate BETWEEN 0 AND 100),
    CONSTRAINT ck_production_expenses_budget_amount CHECK (budget_amount >= 0),
    CONSTRAINT ck_production_expenses_actual_amount CHECK (actual_amount >= 0)
);

CREATE INDEX idx_production_expenses_promoter ON production_expenses (promoter_id, status);
CREATE INDEX idx_production_expenses_show ON production_expenses (show_id);
CREATE INDEX idx_production_expenses_contract ON production_expenses (contract_id) WHERE contract_id IS NOT NULL;
CREATE INDEX idx_production_expenses_email_attachment ON production_expenses (email_attachment_id) WHERE email_attachment_id IS NOT NULL;

COMMENT ON TABLE production_expenses IS 'Gastos de una producción. El caché de un contrato usa el mismo id que el contrato.';
