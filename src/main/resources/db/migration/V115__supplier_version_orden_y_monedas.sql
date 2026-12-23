-- Dos cambios a la vez sobre lo mismo: el segundo recibe un 409 en lugar de pisar al primero.
ALTER TABLE suppliers ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- El orden en que se añadieron los precios no se guardaba. Los que ya hay se quedan en el que tengan ahora.
ALTER TABLE supplier_catalog_items ADD COLUMN position INTEGER NOT NULL DEFAULT 0;
UPDATE supplier_catalog_items t SET position = o.n
FROM (SELECT id, row_number() OVER (PARTITION BY supplier_id ORDER BY ctid) - 1 AS n FROM supplier_catalog_items) o WHERE o.id = t.id;

-- La moneda era texto libre: "eur" o "€" valían. Lo que no es un código ISO pasa a euros, la única moneda con la que trabaja la app.
UPDATE supplier_catalog_items SET unit_price_currency = upper(unit_price_currency) WHERE unit_price_currency <> upper(unit_price_currency);
UPDATE supplier_catalog_items SET unit_price_currency = 'EUR' WHERE unit_price_currency !~ '^[A-Z]{3}$';
ALTER TABLE supplier_catalog_items ADD CONSTRAINT chk_catalog_items_currency CHECK (unit_price_currency ~ '^[A-Z]{3}$');

-- El directorio sale por nombre y siempre dentro de una promotora.
CREATE INDEX idx_suppliers_promoter_name ON suppliers (promoter_id, name, id);
DROP INDEX idx_suppliers_promoter_id;
DROP INDEX idx_suppliers_service_city;
DROP INDEX idx_catalog_items_category;
