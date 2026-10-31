-- ─────────────────────────────────────────────────────────────────────────
-- V72: caché numérico del artista (fee_min / fee_max)
--
-- `fee` sigue siendo el texto libre que escribe la promotora ("800–1.200€").
-- fee_min / fee_max son su lectura numérica en euros, para poder ordenar,
-- filtrar y agregar. La aplicación los recalcula cada vez que se guarda `fee`.
--
-- Backfill: solo se convierten los textos sin ambigüedad (números con punto de
-- millar y coma decimal, p. ej. "800–1.200€", "12.000€", "1500"). Los que llevan
-- "k" ("2k") o no contienen números se dejan en NULL: `fee` conserva el texto
-- original para que la promotora los revise.
-- ─────────────────────────────────────────────────────────────────────────

ALTER TABLE artists
    ADD COLUMN fee_min NUMERIC(12, 2),
    ADD COLUMN fee_max NUMERIC(12, 2);

ALTER TABLE artists
    ADD CONSTRAINT chk_artists_fee_range
    CHECK (fee_min IS NULL OR (fee_min >= 0 AND fee_max IS NOT NULL AND fee_max >= fee_min));

UPDATE artists a
   SET fee_min = r.min_fee,
       fee_max = r.max_fee
  FROM (
        SELECT id, MIN(amount) AS min_fee, MAX(amount) AS max_fee
          FROM (
                SELECT id,
                       REPLACE(REPLACE((regexp_matches(fee, '\d{1,3}(?:\.\d{3})+(?:,\d+)?|\d+(?:,\d+)?', 'g'))[1], '.', ''), ',', '.')::numeric AS amount
                  FROM artists
                 WHERE fee IS NOT NULL
                   AND fee !~* 'k'
               ) parsed
         WHERE amount < 10000000000
         GROUP BY id
       ) r
 WHERE a.id = r.id;
