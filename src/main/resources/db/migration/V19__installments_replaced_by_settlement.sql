-- Qué liquidación canceló cada plazo al aprobarse, para recuperarlo si se anula. De los ya cancelados no se sabe.
ALTER TABLE payment_installments ADD COLUMN replaced_by_settlement_id UUID;

ALTER TABLE payment_installments ADD CONSTRAINT fk_payment_installments_replaced_by_settlement
    FOREIGN KEY (replaced_by_settlement_id) REFERENCES settlements (id) ON DELETE RESTRICT;
ALTER TABLE payment_installments ADD CONSTRAINT ck_payment_installments_replaced_when_cancelled
    CHECK (replaced_by_settlement_id IS NULL OR status = 'CANCELLED');

CREATE INDEX idx_payment_installments_replaced_by_settlement ON payment_installments (replaced_by_settlement_id)
    WHERE replaced_by_settlement_id IS NOT NULL;

COMMENT ON COLUMN payment_installments.replaced_by_settlement_id IS 'La liquidación que lo canceló al aprobarse; NULL si no fue así.';
