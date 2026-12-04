CREATE TABLE IF NOT EXISTS tax_classes (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code TEXT NOT NULL UNIQUE,
    label TEXT NOT NULL
)@@

INSERT INTO tax_classes (code, label)
VALUES ('standard', 'Standard')
ON CONFLICT (code) DO NOTHING@@

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conrelid = 'products'::regclass AND conname = 'fk_products_tax_class'
    ) THEN
        ALTER TABLE products
            ADD CONSTRAINT fk_products_tax_class FOREIGN KEY (tax_class_id) REFERENCES tax_classes (id);
    END IF;
END;
$$@@
