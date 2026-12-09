-- Datos de la promotora como parte contratante: se guardan una vez y rellenan la Parte A de cada contrato.
CREATE TABLE promoter_company_profiles (
    promoter_id    UUID         NOT NULL,
    name           VARCHAR(255),
    tax_id         VARCHAR(50),
    address        VARCHAR(500),
    signatory_name VARCHAR(255),
    signatory_role VARCHAR(120),
    email          VARCHAR(255),
    country        VARCHAR(2),
    tax_resident   BOOLEAN      NOT NULL DEFAULT true,
    updated_at     TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_promoter_company_profiles PRIMARY KEY (promoter_id),
    CONSTRAINT fk_company_profile_promoter  FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE CASCADE
);
