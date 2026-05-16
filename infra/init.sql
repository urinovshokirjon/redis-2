CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS product
(
    id          BIGSERIAL PRIMARY KEY,
    name        TEXT         NOT NULL,
    price       NUMERIC      NOT NULL,
    description TEXT,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- 10,000,000 ta qatorni 100,000 tadan bo'laklarga bo'lib yozish
DO $$
BEGIN
    FOR batch IN 0..99 LOOP
        INSERT INTO product(name, price, description, created_at, updated_at)
        SELECT 'product-' || i,
               (random() * 1000)::numeric(10, 2),
               'description for product ' || i,
               NOW() - interval '1 day' * (random() * 30)::int,
               NOW()
        FROM generate_series(batch * 100000 + 1, (batch + 1) * 100000) AS i;

        COMMIT;
    END LOOP;
END $$;

SELECT count(*) FROM product;
