-- Elimina columnas huérfanas creadas por Hibernate (ddl-auto: update en dev)
-- cuando los campos `attachmentsJson` / `licensesJson` aún no tenían
-- @Column(name = ...) explícito. Las columnas canónicas son las de V37/V38
-- (`venues.licenses`, `show_log_entries.attachments`), que son las que mapean
-- las entidades. Las huérfanas son NOT NULL sin default, así que rompían
-- cualquier INSERT (p. ej. ExpireHoldsService al escribir en la bitácora).
-- IF EXISTS: en bases limpias creadas solo con Flyway estas columnas no existen.

ALTER TABLE show_log_entries DROP COLUMN IF EXISTS attachments_json;
ALTER TABLE venues           DROP COLUMN IF EXISTS licenses_json;
