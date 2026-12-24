-- Dos cambios a la vez sobre lo mismo: el segundo recibe un 409 en lugar de pisar al primero.
ALTER TABLE contracts                 ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE contract_versions         ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE contract_blueprints       ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE promoter_company_profiles ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
-- Aquí "version" ya es cuántas veces se ha redactado la cláusula.
ALTER TABLE clause_templates          ADD COLUMN lock_version BIGINT NOT NULL DEFAULT 0;

-- El listado va por la última actualización.
CREATE INDEX idx_contracts_promoter_updated ON contracts (promoter_id, updated_at DESC, id DESC);
DROP INDEX idx_contracts_promoter_id;

-- Una versión guarda el contrato entero: faltaban la jurisdicción, la ciudad y la fecha. Las anteriores se quedan sin ellas.
ALTER TABLE contract_versions
    ADD COLUMN jurisdiction  VARCHAR(255),
    ADD COLUMN contract_city VARCHAR(100),
    ADD COLUMN contract_date DATE;

-- Al guardar una parte se colaba en el JSON un campo calculado, "empty".
UPDATE contract_versions SET party_a = party_a - 'empty', party_b = party_b - 'empty'
WHERE jsonb_exists(party_a, 'empty') OR jsonb_exists(party_b, 'empty');

-- La moneda era texto libre. Lo que no es un código ISO pasa a euros, la única con la que trabaja la app.
UPDATE contracts SET fee_currency = CASE WHEN upper(fee_currency) ~ '^[A-Z]{3}$' THEN upper(fee_currency) ELSE 'EUR' END
WHERE fee_currency !~ '^[A-Z]{3}$';
UPDATE contract_versions SET financial_terms = jsonb_set(financial_terms, '{feeCurrency}',
    to_jsonb(CASE WHEN upper(financial_terms ->> 'feeCurrency') ~ '^[A-Z]{3}$' THEN upper(financial_terms ->> 'feeCurrency') ELSE 'EUR' END))
WHERE jsonb_typeof(financial_terms) = 'object' AND COALESCE(financial_terms ->> 'feeCurrency', '') !~ '^[A-Z]{3}$';
ALTER TABLE contracts ADD CONSTRAINT chk_contracts_currency CHECK (fee_currency ~ '^[A-Z]{3}$');

-- El registro de un contrato es la prueba de lo que pasó: solo se añade. Únicamente desaparece si se borra el contrato entero, que la
-- aplicación no hace nunca.
CREATE FUNCTION forbid_audit_trail_changes() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF TG_OP = 'DELETE' AND pg_trigger_depth() > 1 THEN
        RETURN OLD;
    END IF;
    RAISE EXCEPTION 'El registro de un contrato no se puede cambiar ni borrar' USING ERRCODE = 'integrity_constraint_violation';
END $$;
CREATE TRIGGER trg_contract_audit_trail_append_only BEFORE UPDATE OR DELETE ON contract_audit_trail
    FOR EACH ROW EXECUTE FUNCTION forbid_audit_trail_changes();
CREATE TRIGGER trg_contract_audit_trail_no_truncate BEFORE TRUNCATE ON contract_audit_trail
    FOR EACH STATEMENT EXECUTE FUNCTION forbid_audit_trail_changes();
