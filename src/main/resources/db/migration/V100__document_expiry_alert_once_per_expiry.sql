-- Un solo aviso por documento y fecha de caducidad. El job diario volvía a crear el aviso cada vez que se marcaba como leído:
-- se queda uno por documento, el leído si lo hay y, si no, el más antiguo.
DELETE FROM document_expiry_alert
WHERE id IN (SELECT id
             FROM (SELECT id, ROW_NUMBER() OVER (PARTITION BY band_member_id, document_type, expiry_date
                                                 ORDER BY read DESC, created_at, id) AS position
                   FROM document_expiry_alert) ranked
             WHERE position > 1);

ALTER TABLE document_expiry_alert
    ADD CONSTRAINT uq_document_expiry_alert_document UNIQUE (band_member_id, document_type, expiry_date);

-- El aviso ya no repite el número del documento, que es un dato personal y también viajaba por email.
UPDATE document_expiry_alert
SET message = regexp_replace(message, '^(El documento \S+) \([^)]*\) ', '\1 ');
