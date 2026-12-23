-- Dos cambios a la vez sobre lo mismo: el segundo recibe un 409 en lugar de pisar al primero.
ALTER TABLE event_quotes ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- Las líneas van en el orden del rider, que no se guardaba. Las que ya hay se quedan en el que tengan ahora.
ALTER TABLE quote_lines ADD COLUMN position INTEGER NOT NULL DEFAULT 0;
UPDATE quote_lines t SET position = o.n
FROM (SELECT id, row_number() OVER (PARTITION BY quote_id ORDER BY ctid) - 1 AS n FROM quote_lines) o WHERE o.id = t.id;

-- La moneda era texto libre. Lo que no es un código ISO pasa a euros, la única con la que trabaja la app.
UPDATE event_quotes SET currency = upper(currency) WHERE currency <> upper(currency);
UPDATE event_quotes SET currency = 'EUR' WHERE currency !~ '^[A-Z]{3}$';
UPDATE quote_lines SET unit_cost_currency = upper(unit_cost_currency) WHERE unit_cost_currency <> upper(unit_cost_currency);
UPDATE quote_lines SET unit_cost_currency = 'EUR' WHERE unit_cost_currency !~ '^[A-Z]{3}$';

-- Una línea en otra moneda impedía abrir la cotización entera. Queda sin proveedor para volver a elegirlo.
UPDATE quote_lines ql SET supplier_id = NULL, catalog_item_id = NULL, unit_cost_amount = NULL, unit_cost_currency = NULL
FROM event_quotes q WHERE q.id = ql.quote_id AND ql.unit_cost_currency <> q.currency;

ALTER TABLE event_quotes ADD CONSTRAINT chk_event_quotes_currency CHECK (currency ~ '^[A-Z]{3}$');
ALTER TABLE quote_lines ADD CONSTRAINT chk_quote_lines_unit_cost CHECK ((unit_cost_amount IS NULL) = (unit_cost_currency IS NULL));
