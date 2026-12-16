ALTER TABLE conversions
    ADD COLUMN sale_amount NUMERIC(12, 2);

ALTER TABLE conversions
    ADD CONSTRAINT chk_conversion_sale_amount_positive
    CHECK (sale_amount IS NULL OR sale_amount > 0);