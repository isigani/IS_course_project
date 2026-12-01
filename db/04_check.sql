\set QUIET on
SET search_path TO sharely_core;
BEGIN;

CREATE PROCEDURE pg_temp.expect_error(p_title TEXT, p_sql TEXT) AS $$
BEGIN
    EXECUTE p_sql;
    RAISE NOTICE '% -> ошибки НЕТ (это плохо)', p_title;
EXCEPTION WHEN OTHERS THEN
    RAISE NOTICE '% -> %', p_title, SQLERRM;
END;
$$ LANGUAGE plpgsql;

\echo '=== 1. Ограничения целостности ==='
CALL pg_temp.expect_error('Пересечение аренд одной единицы',
  $q$INSERT INTO rental (client_id, unit_id, point_id, start_date, end_date, delivery_type, rent_amount,
     deposit_amount, status, pickup_code) VALUES (2, 17, 1, CURRENT_DATE + 2, CURRENT_DATE + 4, 'PICKUP',
     1000, 1000, 'CONFIRMED', '000001')$q$);
CALL pg_temp.expect_error('Технологический день после аренды',
  $q$INSERT INTO rental (client_id, unit_id, point_id, start_date, end_date, delivery_type, rent_amount,
     deposit_amount, status, pickup_code) VALUES (2, 17, 1, CURRENT_DATE + 3, CURRENT_DATE + 4, 'PICKUP',
     1000, 1000, 'CONFIRMED', '000001')$q$);
CALL pg_temp.expect_error('Единица из другого пункта',
  $q$INSERT INTO rental (client_id, unit_id, point_id, start_date, end_date, delivery_type, rent_amount,
     deposit_amount, status, pickup_code) VALUES (2, 3, 1, CURRENT_DATE + 10, CURRENT_DATE + 11, 'PICKUP',
     1000, 1000, 'CONFIRMED', '000001')$q$);
CALL pg_temp.expect_error('Недопустимый переход статуса',
  $q$UPDATE rental SET status = 'ACTIVE' WHERE id = 1$q$);
CALL pg_temp.expect_error('Вторая неоплаченная бронь',
  $q$INSERT INTO rental (client_id, unit_id, point_id, start_date, end_date, delivery_type, rent_amount,
     deposit_amount, pickup_code, expires_at) VALUES (6, 19, 1, CURRENT_DATE + 10, CURRENT_DATE + 11, 'PICKUP',
     1000, 1000, '000001', NOW())$q$);
CALL pg_temp.expect_error('Курьер без адреса',
  $q$UPDATE rental SET delivery_type = 'COURIER' WHERE id = 104$q$);
CALL pg_temp.expect_error('Клиент младше 18 лет',
  $q$UPDATE client_profile SET birth_date = CURRENT_DATE - INTERVAL '17 years' WHERE id = 8$q$);
CALL pg_temp.expect_error('Профиль клиента у сотрудника',
  $q$INSERT INTO client_profile (user_id, birth_date, pd_consent_at) VALUES (3, '1990-01-01', NOW())$q$);
CALL pg_temp.expect_error('Акт выдачи составляет техник',
  $q$INSERT INTO handover_act (rental_id, act_type, employee_id, point_id, completeness, client_confirmed_at)
     VALUES (104, 'ISSUE', 6, 3, 'полная', NOW())$q$);
CALL pg_temp.expect_error('Один паспорт у двух клиентов',
  $q$UPDATE client_profile SET passport_encrypted = '\x00', passport_hash = (SELECT passport_hash FROM
     client_profile WHERE id = 1), verification = 'PENDING' WHERE id = 8$q$);
CALL pg_temp.expect_error('Возврат больше платежа',
  $q$INSERT INTO sharely_payment.payment (rental_id, type, amount, refund_of_id, idempotency_key)
     SELECT rental_id, 'REFUND', amount + 1, id, 'test-refund' FROM sharely_payment.payment
     WHERE idempotency_key = 'rent-101'$q$);
CALL pg_temp.expect_error('Повтор ключа идемпотентности',
  $q$INSERT INTO sharely_payment.payment (rental_id, type, amount, idempotency_key)
     VALUES (101, 'EXTENSION', 100, 'rent-101')$q$);
CALL pg_temp.expect_error('Отзыв до завершения аренды',
  $q$INSERT INTO sharely_rating.review (rental_id, score) VALUES (101, 5)$q$);
CALL pg_temp.expect_error('Второй действующий отзыв по аренде',
  $q$INSERT INTO sharely_rating.review (rental_id, score) VALUES (1, 4)$q$);
CALL pg_temp.expect_error('Изменение истории рейтинга',
  $q$UPDATE sharely_rating.rating_event SET delta = 100 WHERE id = 1$q$);
CALL pg_temp.expect_error('Пересечение диапазонов уровней',
  $q$INSERT INTO trust_level VALUES (6, 'TEST', 'Тест', 50, 70, 1, 1, 1, 'A', 0)$q$);
CALL pg_temp.expect_error('Зачет аренды больше 30 % цены',
  $q$INSERT INTO buyout (rental_id, price, rent_credit, deposit_credit) VALUES (101, 10000, 5000, 0)$q$);
CALL pg_temp.expect_error('Перемещение единицы, которая в аренде',
  $q$INSERT INTO transfer (unit_id, from_point_id, to_point_id, reason) VALUES (17, 1, 2, 'AUTO')$q$);

\echo ''
\echo '=== 2. P000: поиск в категории «Развлечения» на 3 дня вперед ==='
SELECT m.id, m.name, m.daily_rate, m.cost_class,
       (SELECT COUNT(*) FROM equipment_unit AS u
         WHERE u.model_id = m.id
           AND u.status IN ('READY', 'RENTED', 'INSPECTION')
           AND NOT EXISTS (
               SELECT 1 FROM rental AS r
                WHERE r.unit_id = u.id AND r.status NOT IN ('CANCELLED', 'NO_SHOW')
                  AND r.start_date <= CURRENT_DATE + 3 + 1 AND r.end_date + 1 >= CURRENT_DATE + 1)) AS free_count,
       (SELECT ROUND(AVG(rv.score), 1)
          FROM sharely_rating.review AS rv
          JOIN rental AS r ON r.id = rv.rental_id
          JOIN equipment_unit AS u ON u.id = r.unit_id
         WHERE u.model_id = m.id AND NOT rv.hidden) AS avg_score
FROM equipment_model AS m
WHERE m.published AND m.category_id = 4
ORDER BY m.daily_rate;

\echo '=== 3. S002: свободные единицы PlayStation 5 в пункте 1 на 3 дня вперед ==='
SELECT u.id, u.inventory_number, u.status
FROM equipment_unit AS u
WHERE u.model_id = 7 AND u.point_id = 1
  AND u.status IN ('READY', 'RENTED', 'INSPECTION')
  AND NOT EXISTS (
      SELECT 1 FROM rental AS r
       WHERE r.unit_id = u.id AND r.status NOT IN ('CANCELLED', 'NO_SHOW')
         AND r.start_date <= CURRENT_DATE + 3 + 1 AND r.end_date + 1 >= CURRENT_DATE + 1)
ORDER BY u.id;

\echo '=== 4. S000: неоплаченная бронь 105, срок оплаты истек ==='
UPDATE rental SET expires_at = NOW() - INTERVAL '1 minute' WHERE id = 105;
WITH expired AS (
    UPDATE rental
       SET status = 'CANCELLED'
     WHERE status = 'AWAITING_PAYMENT'
       AND expires_at < NOW()
    RETURNING client_id
)
UPDATE client_profile
   SET booking_blocked_until = NOW() + (SELECT value::INTEGER FROM setting
                                         WHERE key = 'booking.pause_minutes') * INTERVAL '1 minute'
 WHERE id IN (SELECT client_id FROM expired);
SELECT r.id, r.status, c.booking_blocked_until > NOW() AS pause_active
FROM rental AS r
JOIN client_profile AS c ON c.id = r.client_id
WHERE r.id = 105;

ROLLBACK;
