-- Plantillas como lista ordenada de cláusulas, y aspecto propio (logo, color, pie) en los contratos.

-- Los logos no se sobrescriben: cada contrato sigue apuntando al que tenía.
CREATE TABLE contract_logos (
    id           UUID        NOT NULL,
    promoter_id  UUID        NOT NULL,
    content      BYTEA       NOT NULL,
    content_type VARCHAR(20) NOT NULL,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_contract_logos PRIMARY KEY (id),
    CONSTRAINT fk_contract_logos_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE CASCADE
);

ALTER TABLE promoter_company_profiles
    ADD COLUMN logo_id      UUID,
    ADD COLUMN accent_color VARCHAR(7),
    ADD COLUMN footer_text  VARCHAR(500);

ALTER TABLE contracts ADD COLUMN layout JSONB;

CREATE TABLE contract_blueprints (
    id            UUID         NOT NULL,
    promoter_id   UUID,                       -- NULL = plantilla de sistema
    type          VARCHAR(30)  NOT NULL,
    name          VARCHAR(160) NOT NULL,
    clauses       JSONB        NOT NULL DEFAULT '[]',
    payment_terms JSONB        NOT NULL DEFAULT '[]',
    jurisdiction  VARCHAR(160),
    layout        JSONB,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_contract_blueprints PRIMARY KEY (id),
    CONSTRAINT fk_contract_blueprints_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE CASCADE
);

CREATE INDEX idx_contract_blueprints_promoter ON contract_blueprints (promoter_id);

-- Una plantilla de sistema por tipo, con sus cláusulas habituales.
INSERT INTO contract_blueprints (id, type, name, clauses)
SELECT t.id::uuid, t.type, t.name,
       jsonb_agg(jsonb_build_object('title', c.title, 'content', c.content_template) ORDER BY c.code)
  FROM (VALUES ('00000000-0000-0000-0083-000000000001', 'PERFORMANCE', 'Actuación en directo'),
               ('00000000-0000-0000-0083-000000000002', 'REPRESENTATION', 'Representación artística'),
               ('00000000-0000-0000-0083-000000000003', 'TICKETING', 'Venta de entradas'),
               ('00000000-0000-0000-0083-000000000004', 'PRIVATE_FESTIVAL', 'Festival privado')) AS t (id, type, name)
  JOIN clause_templates c
    ON c.system_default AND c.active AND jsonb_exists(c.applicable_types, t.type)
 GROUP BY t.id, t.type, t.name;

-- Las plantillas propias del editor antiguo (texto libre) se conservan como plantilla de una sola cláusula.
-- La tabla contract_templates se deja intacta como respaldo.
INSERT INTO contract_blueprints (id, promoter_id, type, name, clauses, created_at, updated_at)
SELECT id, promoter_id, type, left(name, 160),
       jsonb_build_array(jsonb_build_object('title', name, 'content', body_markdown)), created_at, created_at
  FROM contract_templates
 WHERE promoter_id IS NOT NULL AND active;
