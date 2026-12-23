-- Bloqueo optimista en las tablas de artist que cambian después de crearse.
ALTER TABLE epk_share_link         ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE document_expiry_alert  ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE artist_explore_profile ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- El papel en la banda es opcional en el formulario.
ALTER TABLE band_member ALTER COLUMN role_in_band DROP NOT NULL;

-- Claves ajenas sin índice: se recorren al borrar un artista o una promotora.
CREATE INDEX idx_document_expiry_alert_artist ON document_expiry_alert (artist_id);
CREATE INDEX idx_epk_share_link_promoter      ON epk_share_link (promoter_id);
