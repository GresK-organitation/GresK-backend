-- Dos cambios a la vez sobre el mismo gasto: el segundo recibe un 409 en lugar de pisar al primero.
ALTER TABLE production_expenses ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
