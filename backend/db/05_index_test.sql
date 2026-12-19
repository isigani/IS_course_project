\set QUIET on
\pset pager off
BEGIN;

INSERT INTO app_user (full_name, email, phone, password_hash, role)
SELECT 'Тестовый клиент ' || g, 'load' || g || '@test.ru', '+7999' || LPAD(g::TEXT, 7, '0'), REPEAT('x', 60), 'CLIENT'
FROM GENERATE_SERIES(1, 500) AS g;
INSERT INTO client_profile (user_id, birth_date, pd_consent_at)
SELECT id, DATE '1995-01-01', NOW() FROM app_user WHERE email LIKE 'load%';

INSERT INTO equipment_unit (model_id, inventory_number, point_id)
SELECT 1 + g % 11, 'LT-' || g, 1 + g % 3 FROM GENERATE_SERIES(1, 3000) AS g;

ALTER TABLE rental DISABLE TRIGGER rental_unit_trg;
INSERT INTO rental (client_id, unit_id, point_id, start_date, end_date, delivery_type, rent_amount,
                    deposit_amount, status, pickup_code, created_at)
SELECT c.id, u.id, u.point_id, CURRENT_DATE - 200 + k * 6, CURRENT_DATE - 200 + k * 6 + 3, 'PICKUP',
       1000, 5000, 'CLOSED', '000000', NOW()
FROM equipment_unit AS u
CROSS JOIN GENERATE_SERIES(0, 32) AS k
JOIN client_profile AS c ON c.id = (SELECT MIN(id) FROM client_profile) + (u.id * 7 + k) % 500
WHERE u.inventory_number LIKE 'LT-%';

INSERT INTO rental (client_id, unit_id, point_id, start_date, end_date, delivery_type, rent_amount,
                    deposit_amount, status, pickup_code, expires_at)
SELECT c.id, u.id, u.point_id, CURRENT_DATE + 5, CURRENT_DATE + 6, 'PICKUP', 1000, 5000,
       'AWAITING_PAYMENT', '000000', NOW() - INTERVAL '5 minutes'
FROM (SELECT id, point_id, ROW_NUMBER() OVER (ORDER BY id) AS rn FROM equipment_unit
      WHERE inventory_number LIKE 'LT-%' LIMIT 20) AS u
JOIN (SELECT id, ROW_NUMBER() OVER (ORDER BY id) AS rn FROM client_profile
      WHERE id > 8 LIMIT 20) AS c ON c.rn = u.rn;

ALTER TABLE rental ENABLE TRIGGER rental_unit_trg;
ANALYZE rental, equipment_unit, client_profile;
SELECT (SELECT COUNT(*) FROM rental) AS rentals, (SELECT COUNT(*) FROM equipment_unit) AS units;

\echo '=== С индексами ==='
\echo '--- S002: свободные единицы модели в пункте на даты'
EXPLAIN (ANALYZE, COSTS OFF, SUMMARY ON)
SELECT u.id FROM equipment_unit AS u
WHERE u.model_id = 1 AND u.point_id = 1 AND u.status IN ('READY', 'RENTED', 'INSPECTION')
  AND NOT EXISTS (SELECT 1 FROM rental AS r WHERE r.unit_id = u.id AND r.status NOT IN ('CANCELLED', 'NO_SHOW')
                  AND r.start_date <= CURRENT_DATE + 13 AND r.end_date + 1 >= CURRENT_DATE + 10);
\echo '--- C009: история аренд клиента'
EXPLAIN (ANALYZE, COSTS OFF, SUMMARY ON)
SELECT * FROM rental WHERE client_id = 100 ORDER BY start_date DESC;
\echo '--- S000: неоплаченные брони с истекшим сроком (частичный уникальный индекс rental_one_unpaid_uq)'
EXPLAIN (ANALYZE, COSTS OFF, SUMMARY ON)
SELECT id FROM rental WHERE status = 'AWAITING_PAYMENT' AND expires_at < NOW();

DROP INDEX rental_unit_period_idx, rental_client_start_idx, unit_model_point_status_idx, rental_one_unpaid_uq;
ANALYZE rental, equipment_unit, client_profile;

\echo '=== Без индексов ==='
\echo '--- S002: свободные единицы модели в пункте на даты'
EXPLAIN (ANALYZE, COSTS OFF, SUMMARY ON)
SELECT u.id FROM equipment_unit AS u
WHERE u.model_id = 1 AND u.point_id = 1 AND u.status IN ('READY', 'RENTED', 'INSPECTION')
  AND NOT EXISTS (SELECT 1 FROM rental AS r WHERE r.unit_id = u.id AND r.status NOT IN ('CANCELLED', 'NO_SHOW')
                  AND r.start_date <= CURRENT_DATE + 13 AND r.end_date + 1 >= CURRENT_DATE + 10);
\echo '--- C009: история аренд клиента'
EXPLAIN (ANALYZE, COSTS OFF, SUMMARY ON)
SELECT * FROM rental WHERE client_id = 100 ORDER BY start_date DESC;
\echo '--- S000: неоплаченные брони с истекшим сроком'
EXPLAIN (ANALYZE, COSTS OFF, SUMMARY ON)
SELECT id FROM rental WHERE status = 'AWAITING_PAYMENT' AND expires_at < NOW();
ROLLBACK;
