-- Contratos, sus versiones y registro, y las plantillas para redactarlos.

-- ── Contratos (contract) ────────────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE contracts (
    id                     UUID           NOT NULL,
    promoter_id            UUID           NOT NULL,
    type                   VARCHAR(20)    NOT NULL,
    status                 VARCHAR(20)    NOT NULL DEFAULT 'DRAFT',
    reference_number       VARCHAR(20)    NOT NULL,
    party_a_name           VARCHAR(255),
    party_a_tax_id         VARCHAR(50),
    party_a_address        VARCHAR(500),
    party_a_signatory_name VARCHAR(255),
    party_a_signatory_role VARCHAR(100),
    party_a_email          VARCHAR(255),
    party_b_name           VARCHAR(255),
    party_b_tax_id         VARCHAR(50),
    party_b_address        VARCHAR(500),
    party_b_signatory_name VARCHAR(255),
    party_b_signatory_role VARCHAR(100),
    party_b_email          VARCHAR(255),
    perf_venue             VARCHAR(255),
    perf_event_date        DATE,
    perf_duration_minutes  INTEGER,
    perf_show_time         VARCHAR(20),
    fee_amount             NUMERIC(12, 2),
    fee_currency           VARCHAR(10)    NOT NULL DEFAULT 'EUR',
    payment_terms          JSONB,
    clauses                JSONB          NOT NULL DEFAULT '[]',
    jurisdiction           VARCHAR(255),
    contract_city          VARCHAR(100),
    contract_date          DATE,
    linked_event_id        UUID,
    linked_artist_id       UUID,
    linked_rider_id        UUID,
    signed_pdf_asset_id    VARCHAR(512),
    share_token            VARCHAR(36),
    party_a_country        VARCHAR(2),
    party_a_tax_resident   BOOLEAN        NOT NULL DEFAULT TRUE,
    party_b_country        VARCHAR(2),
    party_b_tax_resident   BOOLEAN        NOT NULL DEFAULT TRUE,
    current_version_number INTEGER        NOT NULL DEFAULT 1,
    wht_type               VARCHAR(30)    NOT NULL DEFAULT 'NONE',
    wht_rate_percentage    NUMERIC(5, 2),
    wht_tax_base           NUMERIC(12, 2),
    wht_withheld_amount    NUMERIC(12, 2),
    wht_exemption_reason   VARCHAR(255),
    show_id                UUID,
    link_status            VARCHAR(12)    NOT NULL DEFAULT 'UNASSIGNED',
    layout                 JSONB,
    version                BIGINT         NOT NULL DEFAULT 0,
    created_at             TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at             TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_contracts PRIMARY KEY (id),
    CONSTRAINT uq_contracts_share_token UNIQUE (share_token),
    CONSTRAINT uq_contracts_ref_number UNIQUE (promoter_id, reference_number),
    CONSTRAINT fk_contracts_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE RESTRICT,
    CONSTRAINT fk_contracts_show FOREIGN KEY (show_id) REFERENCES shows (id) ON DELETE SET NULL,
    CONSTRAINT ck_contracts_type CHECK (type IN ('PERFORMANCE', 'REPRESENTATION', 'TICKETING', 'PRIVATE_FESTIVAL')),
    CONSTRAINT ck_contracts_status CHECK (status IN (
        'DRAFT', 'SENT', 'DELIVERED', 'SIGNED', 'ARCHIVED', 'CANCELLED', 'VOIDED')),
    CONSTRAINT ck_contracts_wht_type CHECK (wht_type IN (
        'NONE', 'IRNR_NON_RESIDENT', 'IRPF_DOMESTIC', 'EU_REVERSE_CHARGE')),
    CONSTRAINT ck_contracts_link_status CHECK (link_status IN ('UNASSIGNED', 'LINKED', 'GENERAL')),
    CONSTRAINT ck_contracts_fee_currency CHECK (fee_currency ~ '^[A-Z]{3}$'),
    CONSTRAINT ck_contracts_wht_rate_percentage CHECK (wht_rate_percentage BETWEEN 0 AND 100),
    CONSTRAINT ck_contracts_current_version_number CHECK (current_version_number >= 1),
    CONSTRAINT ck_contracts_perf_duration_minutes CHECK (perf_duration_minutes >= 0),
    CONSTRAINT ck_contracts_fee_amount CHECK (fee_amount >= 0),
    CONSTRAINT ck_contracts_wht_tax_base CHECK (wht_tax_base >= 0),
    CONSTRAINT ck_contracts_wht_withheld_amount CHECK (wht_withheld_amount >= 0)
);

CREATE INDEX idx_contracts_linked_artist ON contracts (linked_artist_id) WHERE linked_artist_id IS NOT NULL;
CREATE INDEX idx_contracts_linked_event ON contracts (linked_event_id) WHERE linked_event_id IS NOT NULL;
CREATE INDEX idx_contracts_promoter_status ON contracts (promoter_id, status);
CREATE INDEX idx_contracts_promoter_type ON contracts (promoter_id, type);
CREATE INDEX idx_contracts_promoter_updated ON contracts (promoter_id, updated_at DESC, id DESC);
CREATE INDEX idx_contracts_show ON contracts (show_id) WHERE show_id IS NOT NULL;
CREATE INDEX idx_contracts_signed_fee ON contracts (promoter_id, fee_amount) WHERE status = 'SIGNED';
CREATE INDEX idx_contracts_unassigned ON contracts (promoter_id) WHERE link_status = 'UNASSIGNED';

COMMENT ON TABLE contracts IS 'Contratos de una promotora. Las partes y los importes van copiados en el propio contrato.';

CREATE TABLE contract_versions (
    id                  UUID          NOT NULL,
    contract_id         UUID          NOT NULL,
    version_number      INTEGER       NOT NULL,
    status              VARCHAR(20)   NOT NULL DEFAULT 'CURRENT',
    party_a             JSONB,
    party_b             JSONB,
    performance_details JSONB,
    financial_terms     JSONB,
    clauses             JSONB         NOT NULL DEFAULT '[]',
    change_summary      VARCHAR(1000),
    created_by          VARCHAR(255),
    jurisdiction        VARCHAR(255),
    contract_city       VARCHAR(100),
    contract_date       DATE,
    version             BIGINT        NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_contract_versions PRIMARY KEY (id),
    CONSTRAINT uq_contract_versions_contract_version_number UNIQUE (contract_id, version_number),
    CONSTRAINT fk_contract_versions_contract FOREIGN KEY (contract_id) REFERENCES contracts (id) ON DELETE CASCADE,
    CONSTRAINT ck_contract_versions_status CHECK (status IN ('CURRENT', 'SUPERSEDED')),
    CONSTRAINT ck_contract_versions_version_number CHECK (version_number >= 1)
);

COMMENT ON TABLE contract_versions IS 'Versiones anteriores y actual de un contrato.';

CREATE TABLE contract_audit_trail (
    id          UUID         NOT NULL,
    contract_id UUID         NOT NULL,
    action      VARCHAR(40)  NOT NULL,
    actor       VARCHAR(255) NOT NULL,
    occurred_at TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    metadata    JSONB,

    CONSTRAINT pk_contract_audit_trail PRIMARY KEY (id),
    CONSTRAINT fk_contract_audit_trail_contract FOREIGN KEY (contract_id) REFERENCES contracts (id) ON DELETE CASCADE,
    CONSTRAINT ck_contract_audit_trail_action CHECK (action IN (
        'CREATED', 'CLONED', 'MARKED_SENT', 'SENT_BY_EMAIL', 'REOPENED', 'SIGNED', 'SIGNED_PDF_UPLOADED', 'ARCHIVED',
        'CANCELLED', 'VERSION_CREATED', 'SHARE_LINK_GENERATED', 'SHARE_LINK_REVOKED', 'UPDATED', 'PDF_GENERATED',
        'SENT_FOR_SIGNATURE', 'ENVELOPE_DELIVERED', 'SIGNER_SIGNED', 'DECLINED', 'VOIDED'))
);

CREATE INDEX idx_contract_audit_trail_contract ON contract_audit_trail (contract_id, occurred_at);

COMMENT ON TABLE contract_audit_trail IS 'Registro de lo que pasa con un contrato. Solo se añaden filas: un disparador impide cambiarlas o borrarlas.';

CREATE FUNCTION forbid_audit_trail_changes() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    -- Dentro de otro disparador es el borrado en cascada del contrato entero
    IF TG_OP = 'DELETE' AND pg_trigger_depth() > 1 THEN
        RETURN OLD;
    END IF;
    RAISE EXCEPTION 'El registro de un contrato no se puede cambiar ni borrar' USING ERRCODE = 'integrity_constraint_violation';
END $$;

CREATE TRIGGER trg_contract_audit_trail_append_only
    BEFORE UPDATE OR DELETE ON contract_audit_trail
    FOR EACH ROW EXECUTE FUNCTION forbid_audit_trail_changes();

CREATE TRIGGER trg_contract_audit_trail_no_truncate
    BEFORE TRUNCATE ON contract_audit_trail
    FOR EACH STATEMENT EXECUTE FUNCTION forbid_audit_trail_changes();

-- ── Plantillas (contract) ───────────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE clause_templates (
    id                 UUID         NOT NULL,
    promoter_id        UUID,
    code               VARCHAR(60)  NOT NULL,
    category           VARCHAR(30)  NOT NULL,
    title              VARCHAR(255) NOT NULL,
    content_template   TEXT         NOT NULL,
    applicable_types   JSONB        NOT NULL DEFAULT '[]',
    jurisdiction_scope VARCHAR(10)  NOT NULL DEFAULT 'ANY',
    system_default     BOOLEAN      NOT NULL DEFAULT FALSE,
    version            INTEGER      NOT NULL DEFAULT 1,
    active             BOOLEAN      NOT NULL DEFAULT TRUE,
    lock_version       BIGINT       NOT NULL DEFAULT 0,
    created_at         TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_clause_templates PRIMARY KEY (id),
    CONSTRAINT uq_clause_templates_code UNIQUE (code),
    CONSTRAINT fk_clause_templates_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE CASCADE,
    CONSTRAINT ck_clause_templates_category CHECK (category IN (
        'FORCE_MAJEURE', 'CANCELLATION', 'EXCLUSIVITY_TERRITORIAL', 'RIDER_ANNEX', 'PAYMENT', 'CONFIDENTIALITY',
        'CUSTOM'))
);

CREATE INDEX idx_clause_templates_category ON clause_templates (category);
CREATE INDEX idx_clause_templates_promoter ON clause_templates (promoter_id) WHERE promoter_id IS NOT NULL;
CREATE INDEX idx_clause_templates_system_default ON clause_templates (system_default) WHERE system_default;

COMMENT ON TABLE clause_templates IS 'Cláusulas reutilizables. Sin promotora son de sistema. version es la revisión del texto; lock_version, la de concurrencia.';

CREATE TABLE contract_blueprints (
    id            UUID         NOT NULL,
    promoter_id   UUID,
    type          VARCHAR(30)  NOT NULL,
    name          VARCHAR(160) NOT NULL,
    clauses       JSONB        NOT NULL DEFAULT '[]',
    payment_terms JSONB        NOT NULL DEFAULT '[]',
    jurisdiction  VARCHAR(160),
    layout        JSONB,
    version       BIGINT       NOT NULL DEFAULT 0,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_contract_blueprints PRIMARY KEY (id),
    CONSTRAINT fk_contract_blueprints_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE CASCADE,
    CONSTRAINT ck_contract_blueprints_type CHECK (type IN (
        'PERFORMANCE', 'REPRESENTATION', 'TICKETING', 'PRIVATE_FESTIVAL'))
);

CREATE INDEX idx_contract_blueprints_promoter ON contract_blueprints (promoter_id);

COMMENT ON TABLE contract_blueprints IS 'Plantillas de contrato: una lista ordenada de cláusulas. Sin promotora son de sistema.';

-- ── Datos fiscales e imagen de la promotora (contract) ──────────────────────────────────────────────────────────────

CREATE TABLE promoter_company_profiles (
    promoter_id    UUID         NOT NULL,
    name           VARCHAR(255),
    tax_id         VARCHAR(50),
    address        VARCHAR(500),
    signatory_name VARCHAR(255),
    signatory_role VARCHAR(120),
    email          VARCHAR(255),
    country        VARCHAR(2),
    tax_resident   BOOLEAN      NOT NULL DEFAULT TRUE,
    logo_id        UUID,
    accent_color   VARCHAR(7),
    footer_text    VARCHAR(500),
    version        BIGINT       NOT NULL DEFAULT 0,
    updated_at     TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_promoter_company_profiles PRIMARY KEY (promoter_id),
    CONSTRAINT fk_promoter_company_profiles_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE CASCADE
);

COMMENT ON TABLE promoter_company_profiles IS 'Datos fiscales de la promotora y aspecto de sus contratos.';

CREATE TABLE contract_logos (
    id           UUID        NOT NULL,
    promoter_id  UUID        NOT NULL,
    content      BYTEA       NOT NULL,
    content_type VARCHAR(20) NOT NULL,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_contract_logos PRIMARY KEY (id),
    CONSTRAINT fk_contract_logos_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE CASCADE,
    CONSTRAINT ck_contract_logos_content_type CHECK (content_type IN ('image/png', 'image/jpeg'))
);

CREATE INDEX idx_contract_logos_promoter ON contract_logos (promoter_id);

COMMENT ON TABLE contract_logos IS 'Logos de los contratos. No se sobrescriben: cada contrato conserva el que tenía.';
