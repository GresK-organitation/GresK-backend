-- Reordenar una lista, o quitar un elemento que no sea el último, mueve varias posiciones en la misma transacción y por el camino dos
-- coinciden. La unicidad se comprueba al confirmar, cuando ya están todas en su sitio.
ALTER TABLE curated_list_items DROP CONSTRAINT uq_curated_list_items_pos;
ALTER TABLE curated_list_items ADD CONSTRAINT uq_curated_list_items_pos UNIQUE (list_id, position) DEFERRABLE INITIALLY DEFERRED;
