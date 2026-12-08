-- =============================================================
-- Wiremit transfers service: database schema (PostgreSQL)
-- =============================================================

-- Drop in reverse dependency order so the file can be re-run
-- during development. (On a fresh Docker volume these do nothing.)
DROP TABLE IF EXISTS transfers;
DROP TABLE IF EXISTS recipients;
DROP TABLE IF EXISTS customers;


-- -------------------------------------------------------------
-- customers: the people who send money
-- -------------------------------------------------------------
CREATE TABLE customers (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    full_name   VARCHAR(100) NOT NULL,
    email       VARCHAR(255) NOT NULL UNIQUE
);


-- -------------------------------------------------------------
-- recipients: people a customer has saved. Each belongs to
-- exactly one customer.
-- -------------------------------------------------------------
CREATE TABLE recipients (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id  BIGINT       NOT NULL REFERENCES customers (id),
    full_name    VARCHAR(100) NOT NULL
);



-- -------------------------------------------------------------
-- transfers: one row per money transfer
-- -------------------------------------------------------------
CREATE TABLE transfers (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id   BIGINT        NOT NULL REFERENCES customers (id),
    recipient_id  BIGINT        NOT NULL REFERENCES recipients (id),

    -- NUMERIC stores exact decimals. FLOAT would cause rounding errors with money.
    amount        NUMERIC(12,2) NOT NULL CHECK (amount BETWEEN 10 AND 1000),
    fee           NUMERIC(12,2) NOT NULL,
    total         NUMERIC(12,2) NOT NULL,

    status  VARCHAR(10) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'PAID', 'FAILED', 'CANCELLED')),
    created_at    TIMESTAMPTZ   NOT NULL DEFAULT now()

   
);


-- =============================================================
-- Sample data (fake people, example.com emails).

-- =============================================================

-- 4 customers. Customer 4 (Rudo) never sends a transfer, for query (c).
INSERT INTO customers (full_name, email) VALUES
    ('Tendai Moyo',   'tendai.moyo@example.com'),    -- id 1
    ('Chipo Ndlovu',  'chipo.ndlovu@example.com'),   -- id 2
    ('Farai Chikore', 'farai.chikore@example.com'),  -- id 3
    ('Rudo Mutasa',   'rudo.mutasa@example.com');    -- id 4

-- 5 recipients, each owned by one customer.
INSERT INTO recipients (customer_id, full_name) VALUES
    (1, 'Grace Moyo'),      -- id 1
    (1, 'Blessing Moyo'),   -- id 2
    (2, 'Tatenda Ndlovu'),  -- id 3
    (3, 'Nyasha Chikore'),  -- id 4
    (4, 'Kuda Mutasa');     -- id 5

-- 11 transfers. fee = max(2.00, 3% of amount), total = amount + fee.
INSERT INTO transfers (customer_id, recipient_id, amount, fee, total, status, created_at) VALUES
    -- PENDING and older than 1 hour  -> query (a) should show these
    (1, 1,  100.00,  3.00,  103.00, 'PENDING',   now() - INTERVAL '3 hours'),
    (2, 3,   50.00,  2.00,   52.00, 'PENDING',   now() - INTERVAL '2 hours'),
    -- PENDING but recent             -> query (a) should NOT show this
    (3, 4,   75.00,  2.25,   77.25, 'PENDING',   now() - INTERVAL '10 minutes'),

    -- This month
    (1, 2,  250.00,  7.50,  257.50, 'PAID',      date_trunc('month', now()) + INTERVAL '2 hours'),
    (1, 1, 1000.00, 30.00, 1030.00, 'PAID',      date_trunc('month', now()) + INTERVAL '5 hours'),
    (2, 3,   66.67,  2.00,   68.67, 'FAILED',    date_trunc('month', now()) + INTERVAL '3 hours'),
    (3, 4,  500.00, 15.00,  515.00, 'PAID',      date_trunc('month', now()) + INTERVAL '4 hours'),
    (3, 4,   10.00,  2.00,   12.00, 'CANCELLED', date_trunc('month', now()) + INTERVAL '6 hours'),

    -- Last month -> excluded from query (b)
    (1, 2,  300.00,  9.00,  309.00, 'PAID',      date_trunc('month', now()) - INTERVAL '10 days'),
    (2, 3,  150.00,  4.50,  154.50, 'PAID',      date_trunc('month', now()) - INTERVAL '12 days'),
    (3, 4,  820.00, 24.60,  844.60, 'FAILED',    date_trunc('month', now()) - INTERVAL '20 days');