-- V70: atributos personalizados clave-valor en reviews (ej. dresscode -> "formal").
-- Límites (máx. 5 entradas, clave ≤30, valor ≤100) se validan en el dominio.
ALTER TABLE reviews
    ADD COLUMN custom_attributes JSONB NOT NULL DEFAULT '{}'::jsonb;
