-- invoices.sql : schéma, données et requêtes pour le TD push-down

-- 1) Type et tables
DO $$ BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'invoice_status') THEN
    CREATE TYPE invoice_status AS ENUM ('DRAFT','CONFIRMED','PAID');
  END IF;
END $$;

CREATE TABLE IF NOT EXISTS invoice (
  id SERIAL PRIMARY KEY,
  customer_name VARCHAR NOT NULL,
  status invoice_status
);

CREATE TABLE IF NOT EXISTS invoice_line (
  id SERIAL PRIMARY KEY,
  invoice_id INT NOT NULL REFERENCES invoice (id) ON DELETE CASCADE,
  label VARCHAR NOT NULL,
  quantity INT NOT NULL,
  unit_price NUMERIC(10,2) NOT NULL
);

-- 2) Données
TRUNCATE invoice_line, invoice RESTART IDENTITY CASCADE;

INSERT INTO invoice (id, customer_name, status) VALUES
  (1, 'Alice', 'CONFIRMED'),
  (2, 'Bob', 'PAID'),
  (3, 'Charlie', 'DRAFT');

INSERT INTO invoice_line (invoice_id, label, quantity, unit_price) VALUES
  (1, 'Produit A', 2, 100),
  (1, 'Produit B', 1, 50),
  (2, 'Produit A', 5, 100),
  (2, 'Service C', 1, 200),
  (3, 'Produit B', 3, 50);

-- 3) Table TVA
CREATE TABLE IF NOT EXISTS tax_config (
  id SERIAL PRIMARY KEY,
  label VARCHAR NOT NULL,
  rate NUMERIC(5,2) NOT NULL
);

INSERT INTO tax_config (label, rate)
  VALUES ('TVA STANDARD', 20)
ON CONFLICT DO NOTHING;

-- Q1 — Total par facture
-- Résultat attendu: id | customer_name | total
SELECT
  i.id,
  i.customer_name,
  ROUND(COALESCE(SUM(l.quantity * l.unit_price),0),2) AS total
FROM invoice i
LEFT JOIN invoice_line l ON l.invoice_id = i.id
GROUP BY i.id, i.customer_name
ORDER BY i.id;

-- Q2 — Total pour factures CONFIRMED et PAID
SELECT
  i.id,
  i.customer_name,
  i.status,
  ROUND(COALESCE(SUM(l.quantity * l.unit_price),0),2) AS total
FROM invoice i
LEFT JOIN invoice_line l ON l.invoice_id = i.id
WHERE i.status IN ('CONFIRMED','PAID')
GROUP BY i.id, i.customer_name, i.status
ORDER BY i.id;

-- Q3 — Totaux cumulés par statut (une seule ligne)
SELECT
  ROUND(COALESCE(SUM(CASE WHEN i.status = 'PAID' THEN l.quantity * l.unit_price ELSE 0 END),0),2) AS total_paid,
  ROUND(COALESCE(SUM(CASE WHEN i.status = 'CONFIRMED' THEN l.quantity * l.unit_price ELSE 0 END),0),2) AS total_confirmed,
  ROUND(COALESCE(SUM(CASE WHEN i.status = 'DRAFT' THEN l.quantity * l.unit_price ELSE 0 END),0),2) AS total_draft
FROM invoice i
LEFT JOIN invoice_line l ON l.invoice_id = i.id;

-- Q4 — Chiffre d'affaires pondéré (PAID=100%, CONFIRMED=50%, DRAFT=0%)
SELECT
  ROUND(COALESCE(SUM(
    l.quantity * l.unit_price
    * CASE WHEN i.status = 'PAID' THEN 1.0 WHEN i.status = 'CONFIRMED' THEN 0.5 ELSE 0 END
  ),0),2) AS weighted_turnover
FROM invoice i
LEFT JOIN invoice_line l ON l.invoice_id = i.id;

-- Q5-A — Totaux HT, TVA et TTC par facture (utilise `tax_config`)
SELECT
  i.id,
  ROUND(COALESCE(SUM(l.quantity * l.unit_price),0),2) AS total_ht,
  ROUND(COALESCE(SUM(l.quantity * l.unit_price),0) * tc.rate / 100,2) AS total_vat,
  ROUND(COALESCE(SUM(l.quantity * l.unit_price),0) * (1 + tc.rate / 100),2) AS total_ttc
FROM invoice i
LEFT JOIN invoice_line l ON l.invoice_id = i.id
CROSS JOIN (SELECT rate FROM tax_config WHERE label = 'TVA STANDARD' LIMIT 1) tc
GROUP BY i.id, tc.rate
ORDER BY i.id;

-- Q5-B — Chiffre d'affaires TTC pondéré (PAID=100%, CONFIRMED=50%, DRAFT=0%)
SELECT
  ROUND(COALESCE(SUM(
    l.quantity * l.unit_price
    * (1 + tc.rate / 100)
    * CASE WHEN i.status = 'PAID' THEN 1.0 WHEN i.status = 'CONFIRMED' THEN 0.5 ELSE 0 END
  ),0),2) AS weighted_turnover_ttc
FROM invoice i
LEFT JOIN invoice_line l ON l.invoice_id = i.id
CROSS JOIN (SELECT rate FROM tax_config WHERE label = 'TVA STANDARD' LIMIT 1) tc;
