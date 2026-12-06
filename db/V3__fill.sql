SET search_path TO sharely_core;

INSERT INTO trust_level (id, code, name, min_rating, max_rating, deposit_coef, max_days,
                         max_active_rentals, max_cost_class, discount_percent) VALUES
    (1, 'BLOCKED',  'Заблокирован',  0,   9, 1.50,  0, 0, NULL, 0),
    (2, 'LIMITED',  'Ограниченный', 10,  29, 1.50,  3, 1, 'A',  0),
    (3, 'BASIC',    'Базовый',      30,  59, 1.00,  7, 2, 'B',  0),
    (4, 'RELIABLE', 'Надежный',     60,  84, 0.70, 14, 3, 'C',  5),
    (5, 'PREMIUM',  'Премиум',      85, 100, 0.50, 30, 5, 'C', 10);

INSERT INTO setting (key, value, value_type, description) VALUES
    ('booking.hold_minutes',    '30',   'INT',     'Сколько минут неоплаченная бронь удерживает единицу'),
    ('booking.pause_minutes',   '10',   'INT',     'Пауза перед новой бронью после отмены неоплаченной'),
    ('discount.days_3',         '10',   'INT',     'Скидка за аренду от 3 суток, %'),
    ('discount.days_7',         '20',   'INT',     'Скидка за аренду от 7 суток, %'),
    ('discount.max',            '25',   'INT',     'Максимальная суммарная скидка, %'),
    ('delivery.price',          '300',  'DECIMAL', 'Стоимость доставки курьером, руб.'),
    ('penalty.overdue_coef',    '1.5',  'DECIMAL', 'Штраф за сутки просрочки в суточных ставках'),
    ('rental.not_returned_days','3',    'INT',     'Через сколько суток просрочки клиент блокируется'),
    ('buyout.max_rent_credit',  '0.30', 'DECIMAL', 'Максимальный зачет аренды при выкупе, доля цены'),
    ('stock.horizon_days',      '3',    'INT',     'На сколько суток вперед считается свободный запас'),
    ('transfer.min_days',       '7',    'INT',     'Минимальный интервал между перемещениями единицы, сут.'),
    ('rating.on_time',          '3',    'INT',     'Аренда завершена вовремя, без замечаний'),
    ('rating.late_cancel',      '-2',   'INT',     'Отмена менее чем за 24 часа до начала'),
    ('rating.no_show',          '-5',   'INT',     'Неявка за оборудованием'),
    ('rating.overdue',          '-5',   'INT',     'Каждые сутки просрочки возврата'),
    ('rating.overdue_max',      '-20',  'INT',     'Максимальный штраф за просрочку за одну аренду'),
    ('rating.dirt',             '-5',   'INT',     'Загрязнение'),
    ('rating.minor_damage',     '-10',  'INT',     'Незначительное повреждение'),
    ('rating.major_damage',     '-25',  'INT',     'Существенное повреждение'),
    ('rating.not_returned',     '-40',  'INT',     'Невозврат оборудования'),
    ('rating.buyout',           '3',    'INT',     'Аренда завершена выкупом');

INSERT INTO pickup_point (id, name, address, work_hours) VALUES
    (1, 'Sharely Невский',       'Санкт-Петербург, Невский пр., 100',          'ежедневно 10:00-21:00'),
    (2, 'Sharely Купчино',       'Санкт-Петербург, Балканская пл., 5',         'ежедневно 10:00-21:00'),
    (3, 'Sharely Петроградская', 'Санкт-Петербург, Большой пр. П.С., 40',      'пн-сб 11:00-20:00');

INSERT INTO app_user (id, full_name, email, phone, password_hash, role, email_verified, created_at)
SELECT id, full_name, email, phone,
       '$2a$10$ya8djO18Grzgijx1BkXWP.W9l4KRMTM20Uf6jcYRZZUlfAjgDm13C', role, TRUE, NOW() - (id * 7 || ' days')::INTERVAL
FROM (VALUES
    (1,  'Смирнов Олег Петрович',      'admin@sharely.ru',       '+79110000001', 'ADMIN'),
    (2,  'Козлова Анна Сергеевна',     'manager@sharely.ru',     '+79110000002', 'MANAGER'),
    (3,  'Иванов Игорь Андреевич',     'ivanov@sharely.ru',      '+79110000003', 'EMPLOYEE'),
    (4,  'Петрова Мария Олеговна',     'petrova@sharely.ru',     '+79110000004', 'EMPLOYEE'),
    (5,  'Сидоров Алексей Ильич',      'sidorov@sharely.ru',     '+79110000005', 'EMPLOYEE'),
    (6,  'Волков Денис Романович',     'volkov@sharely.ru',      '+79110000006', 'TECHNICIAN'),
    (7,  'Орлова Елена Викторовна',    'orlova@sharely.ru',      '+79110000007', 'TECHNICIAN'),
    (8,  'Кузнецов Артем Дмитриевич',  'artem.k@mail.ru',        '+79210000008', 'CLIENT'),
    (9,  'Морозова Дарья Андреевна',   'dasha.moroz@yandex.ru',  '+79210000009', 'CLIENT'),
    (10, 'Новиков Илья Сергеевич',     'ilya.novikov@gmail.com', '+79210000010', 'CLIENT'),
    (11, 'Федорова Ксения Павловна',   'ksu.fed@mail.ru',        '+79210000011', 'CLIENT'),
    (12, 'Лебедев Максим Олегович',    'max.lebedev@yandex.ru',  '+79210000012', 'CLIENT'),
    (13, 'Соколова Полина Игоревна',   'polina.s@gmail.com',     '+79210000013', 'CLIENT'),
    (14, 'Попов Никита Валерьевич',    'nikita.popov@mail.ru',   '+79210000014', 'CLIENT'),
    (15, 'Васильева Алина Романовна',  'alina.v@yandex.ru',      '+79210000015', 'CLIENT')
) AS source (id, full_name, email, phone, role);
UPDATE app_user SET email_verified = FALSE WHERE id = 15;

INSERT INTO employee_point (user_id, point_id) VALUES
    (3, 1), (4, 2), (5, 3), (3, 2), (6, 1), (6, 2), (7, 3);

UPDATE setting SET value = '30', updated_by = 1 WHERE key = 'booking.hold_minutes';

INSERT INTO client_profile (id, user_id, birth_date, passport_encrypted, passport_hash,
                            verification, verified_by, verified_at, pd_consent_at)
SELECT id, user_id, birth_date,
       CASE WHEN verification <> 'NONE' THEN DECODE(MD5('passport' || id), 'hex') END,
       CASE WHEN verification <> 'NONE' THEN MD5('passport' || id) || MD5('salt' || id) END,
       verification, verified_by,
       CASE WHEN verified_by IS NOT NULL THEN NOW() - INTERVAL '60 days' END,
       NOW() - INTERVAL '90 days'
FROM (VALUES
    (1, 8,  DATE '1995-03-14', 'VERIFIED', 3),
    (2, 9,  DATE '2001-07-02', 'VERIFIED', 4),
    (3, 10, DATE '1988-11-20', 'VERIFIED', 3),
    (4, 11, DATE '1999-01-30', 'VERIFIED', 5),
    (5, 12, DATE '2003-05-17', 'VERIFIED', 4),
    (6, 13, DATE '1992-09-09', 'VERIFIED', 5),
    (7, 14, DATE '2004-12-01', 'PENDING',  NULL),
    (8, 15, DATE '2000-04-25', 'NONE',     NULL)
) AS source (id, user_id, birth_date, verification, verified_by);

INSERT INTO category (id, name, description) VALUES
    (1, 'Клининг',     'Техника для уборки'),
    (2, 'Ремонт',      'Инструмент для ремонта'),
    (3, 'Сад и дача',  'Садовая техника'),
    (4, 'Развлечения', 'Приставки, VR, проекторы'),
    (5, 'Путешествия', 'Туристическое снаряжение');

INSERT INTO equipment_model (id, category_id, name, description, specs, daily_rate, base_deposit,
                             cost_class, buyout_allowed, published) VALUES
    (1,  1, 'Моющий пылесос Karcher SE 4',      'Для чистки ковров и мебели',  '{"мощность": "1000 Вт"}', 600,  8000,  'A', TRUE,  TRUE),
    (2,  1, 'Пароочиститель Karcher SC 3',      'Уборка без химии',            '{"давление": "3,5 бар"}', 450,  6000,  'A', FALSE, TRUE),
    (3,  2, 'Перфоратор Bosch GBH 2-26',        'Сверление и долбление',       '{"энергия удара": "2,7 Дж"}', 400, 7000, 'A', FALSE, TRUE),
    (4,  2, 'Плиткорез Proma PRO-1200',         'Электрический плиткорез',     '{"длина реза": "1200 мм"}', 900, 20000, 'B', FALSE, TRUE),
    (5,  3, 'Газонокосилка Husqvarna LC 140',   'Бензиновая газонокосилка',    '{"ширина": "40 см"}',     800,  15000, 'B', FALSE, TRUE),
    (6,  3, 'Культиватор Huter GMC-7.0',        'Мотокультиватор',             '{"мощность": "7 л.с."}',  1000, 25000, 'B', FALSE, TRUE),
    (7,  4, 'Игровая приставка PlayStation 5',  'С двумя геймпадами',          '{"память": "825 ГБ"}',    900,  30000, 'B', TRUE,  TRUE),
    (8,  4, 'VR-шлем Meta Quest 3',             'Шлем виртуальной реальности', '{"память": "128 ГБ"}',    1000, 35000, 'B', TRUE,  TRUE),
    (9,  4, 'Проектор Epson EH-TW7000',         '4K проектор для дома',        '{"яркость": "3000 лм"}',  1500, 60000, 'C', FALSE, TRUE),
    (10, 5, 'Палатка Tramp Lite Camp 4',        'Четырехместная палатка',      '{"вес": "4,6 кг"}',       350,  5000,  'A', FALSE, TRUE),
    (11, 5, 'SUP-доска Gladiator Pro 10.6',     'Надувная доска с веслом',     '{"длина": "320 см"}',     900,  20000, 'B', FALSE, TRUE),
    (12, 1, 'Робот-мойщик окон Hobot 2S',       'Готовится к публикации',      NULL,                      500,  12000, 'A', FALSE, FALSE);

INSERT INTO model_photo (model_id, url, sort_order) VALUES
    (1, '/uploads/models/1-1.jpg', 0), (1, '/uploads/models/1-2.jpg', 1), (2, '/uploads/models/2-1.jpg', 0),
    (3, '/uploads/models/3-1.jpg', 0), (5, '/uploads/models/5-1.jpg', 0), (7, '/uploads/models/7-1.jpg', 0),
    (7, '/uploads/models/7-2.jpg', 1), (8, '/uploads/models/8-1.jpg', 0), (9, '/uploads/models/9-1.jpg', 0),
    (10, '/uploads/models/10-1.jpg', 0), (11, '/uploads/models/11-1.jpg', 0);

INSERT INTO checklist_item (model_id, text, sort_order) VALUES
    (1, 'Пылесос включается, всасывание есть', 0), (1, 'Насадки и шланг на месте', 1), (1, 'Баки пустые и чистые', 2),
    (3, 'Перфоратор работает во всех режимах', 0), (3, 'Кейс и патрон на месте', 1),
    (7, 'Приставка включается, диски читаются', 0), (7, 'Два геймпада заряжаются', 1), (7, 'Кабели HDMI и питания на месте', 2),
    (8, 'Шлем включается, трекинг работает', 0), (8, 'Контроллеры и зарядка на месте', 1),
    (10, 'Тент и дуги без повреждений', 0), (10, 'Колышки по описи', 1);

INSERT INTO equipment_unit (id, model_id, inventory_number, point_id, buyout_price, created_at)
SELECT id, model_id, 'SH-' || LPAD(id::TEXT, 4, '0'), point_id, buyout_price, NOW() - INTERVAL '120 days'
FROM (VALUES
    (1, 1, 1, 18000), (2, 1, 1, 18000), (3, 1, 2, 19000), (4, 1, 3, 19000),
    (5, 2, 1, NULL), (6, 2, 2, NULL),
    (7, 3, 1, NULL), (8, 3, 2, NULL), (9, 3, 3, NULL),
    (10, 4, 2, NULL), (11, 5, 2, NULL), (12, 5, 3, NULL), (13, 6, 3, NULL),
    (14, 7, 1, 45000), (15, 7, 1, 42000), (16, 7, 3, 45000),
    (17, 8, 1, 48000), (18, 8, 2, 48000), (19, 9, 1, NULL),
    (20, 10, 3, NULL), (21, 10, 3, NULL), (22, 11, 3, NULL), (23, 12, 1, NULL), (24, 1, 1, 18000)
) AS source (id, model_id, point_id, buyout_price);

INSERT INTO stock_norm (model_id, point_id, min_stock) VALUES
    (1, 1, 2), (1, 2, 1), (1, 3, 1), (3, 1, 1), (3, 2, 1), (7, 1, 1), (7, 3, 1), (10, 3, 1);

INSERT INTO damage_price (id, name, severity, amount) VALUES
    (1, 'Загрязнение, нужна дополнительная чистка', 'DIRT',  500),
    (2, 'Потеряна насадка или мелкая деталь',      'MINOR', 1200),
    (3, 'Царапины на корпусе',                      'MINOR', 1500),
    (4, 'Сломан геймпад или контроллер',            'MINOR', 4000),
    (5, 'Трещина корпуса',                          'MAJOR', 7000),
    (6, 'Не включается, нужен ремонт',              'MAJOR', 12000);

CREATE FUNCTION pg_temp.get_setting_num(p_key VARCHAR) RETURNS NUMERIC AS $$
    SELECT value::NUMERIC FROM sharely_core.setting WHERE key = p_key;
$$ LANGUAGE sql STABLE;

CREATE FUNCTION pg_temp.calc_price(p_client BIGINT, p_model BIGINT, p_start DATE, p_end DATE, p_delivery VARCHAR)
RETURNS TABLE (days INTEGER, discount_percent INTEGER, rent_amount NUMERIC,
               deposit_amount NUMERIC, delivery_cost NUMERIC, total NUMERIC) AS $$
DECLARE
    v_model sharely_core.equipment_model%ROWTYPE;
    v_level sharely_core.trust_level%ROWTYPE;
BEGIN
    SELECT * INTO v_model FROM sharely_core.equipment_model WHERE id = p_model;
    SELECT l.* INTO v_level FROM sharely_core.client_profile AS c
        JOIN sharely_core.trust_level AS l ON l.id = c.trust_level_id WHERE c.id = p_client;
    days := p_end - p_start + 1;
    discount_percent := CASE WHEN days >= 7 THEN pg_temp.get_setting_num('discount.days_7')
                             WHEN days >= 3 THEN pg_temp.get_setting_num('discount.days_3')
                             ELSE 0 END + v_level.discount_percent;
    discount_percent := LEAST(discount_percent, pg_temp.get_setting_num('discount.max'));
    rent_amount := ROUND(v_model.daily_rate * days * (100 - discount_percent) / 100, 2);
    deposit_amount := ROUND(v_model.base_deposit * v_level.deposit_coef, -2);
    delivery_cost := CASE WHEN p_delivery = 'COURIER' THEN pg_temp.get_setting_num('delivery.price') ELSE 0 END;
    total := rent_amount + deposit_amount + delivery_cost;
    RETURN NEXT;
END;
$$ LANGUAGE plpgsql STABLE;

CREATE FUNCTION pg_temp.overdue_penalty(p_rental BIGINT, p_returned TIMESTAMPTZ) RETURNS NUMERIC AS $$
    SELECT ROUND(GREATEST(0, CEIL(EXTRACT(EPOCH FROM p_returned - (r.end_date + 1)::TIMESTAMPTZ) / 86400))
                 * m.daily_rate * pg_temp.get_setting_num('penalty.overdue_coef'), 2)
    FROM sharely_core.rental AS r
    JOIN sharely_core.equipment_unit AS u ON u.id = r.unit_id
    JOIN sharely_core.equipment_model AS m ON m.id = u.model_id
    WHERE r.id = p_rental;
$$ LANGUAGE sql STABLE;

CREATE FUNCTION pg_temp.buyout_quote(p_rental BIGINT)
RETURNS TABLE (price NUMERIC, rent_credit NUMERIC, deposit_credit NUMERIC, to_pay NUMERIC, to_refund NUMERIC) AS $$
DECLARE
    v_r     sharely_core.rental%ROWTYPE;
    v_paid  NUMERIC;
BEGIN
    SELECT * INTO v_r FROM sharely_core.rental WHERE id = p_rental;
    IF v_r.status NOT IN ('ACTIVE', 'OVERDUE') THEN
        RAISE EXCEPTION 'Выкуп возможен только во время аренды';
    END IF;
    SELECT u.buyout_price INTO price
    FROM sharely_core.equipment_unit AS u JOIN sharely_core.equipment_model AS m ON m.id = u.model_id
    WHERE u.id = v_r.unit_id AND m.buyout_allowed;
    IF price IS NULL THEN
        RAISE EXCEPTION 'Для этой единицы выкуп не разрешен';
    END IF;
    SELECT COALESCE(SUM(amount), 0) INTO v_paid FROM sharely_payment.payment
    WHERE rental_id = p_rental AND type IN ('RENT', 'EXTENSION') AND status = 'SUCCEEDED';
    rent_credit := LEAST(LEAST(v_paid, v_r.rent_amount), ROUND(price * pg_temp.get_setting_num('buyout.max_rent_credit'), 2));
    deposit_credit := v_r.deposit_amount;
    to_pay := GREATEST(price - rent_credit - deposit_credit, 0);
    to_refund := GREATEST(rent_credit + deposit_credit - price, 0);
    RETURN NEXT;
END;
$$ LANGUAGE plpgsql STABLE;

CREATE FUNCTION pg_temp.add_rating(p_client BIGINT, p_rental BIGINT, p_type VARCHAR, p_delta INTEGER,
                                   p_created TIMESTAMPTZ, p_comment VARCHAR DEFAULT NULL) RETURNS VOID AS $$
DECLARE
    v_after SMALLINT;
BEGIN
    SELECT GREATEST(0, LEAST(100, rating + p_delta)) INTO v_after
    FROM sharely_core.client_profile WHERE id = p_client;
    INSERT INTO sharely_rating.rating_event (client_id, rental_id, event_type, delta, rating_after, comment, created_at)
    VALUES (p_client, p_rental, p_type, p_delta, v_after, p_comment, p_created);
    UPDATE sharely_core.client_profile SET rating = v_after WHERE id = p_client;
END;
$$ LANGUAGE plpgsql;

CREATE FUNCTION pg_temp.past_rental(p_client BIGINT, p_unit BIGINT, p_start DATE, p_days INTEGER,
                                    p_late_days INTEGER, p_damage BIGINT, p_employee BIGINT,
                                    p_tech BIGINT) RETURNS BIGINT AS $$
DECLARE
    v_point  BIGINT;
    v_model  BIGINT;
    v_price  RECORD;
    v_id     BIGINT;
    v_pay    BIGINT;
    v_ret    TIMESTAMPTZ;
    v_insp   BIGINT;
    v_ded    NUMERIC;
    v_refund NUMERIC;
    v_sev    VARCHAR;
BEGIN
    SELECT point_id, model_id INTO v_point, v_model FROM sharely_core.equipment_unit WHERE id = p_unit;
    SELECT * INTO v_price FROM pg_temp.calc_price(p_client, v_model, p_start, p_start + p_days - 1, 'PICKUP');
    INSERT INTO sharely_core.rental (client_id, unit_id, point_id, start_date, end_date, delivery_type,
                                     rent_amount, discount_percent, deposit_amount, status, pickup_code, created_at)
    VALUES (p_client, p_unit, v_point, p_start, p_start + p_days - 1, 'PICKUP', v_price.rent_amount,
            v_price.discount_percent, v_price.deposit_amount, 'CONFIRMED',
            LPAD((v_model * 1111 + p_unit)::TEXT, 6, '0'), p_start - 3)
    RETURNING id INTO v_id;
    INSERT INTO sharely_payment.payment (rental_id, type, amount, status, stripe_payment_id, idempotency_key,
                                         card_last4, created_at)
    VALUES (v_id, 'RENT', v_price.rent_amount + v_price.deposit_amount, 'SUCCEEDED', 'pi_test_' || v_id,
            'rent-' || v_id, LPAD((v_id * 37 % 10000)::TEXT, 4, '0'), p_start - 3)
    RETURNING id INTO v_pay;
    INSERT INTO sharely_core.handover_act (rental_id, act_type, employee_id, point_id, completeness,
                                           client_confirmed_at, created_at)
    VALUES (v_id, 'ISSUE', p_employee, v_point, 'Полная комплектация', p_start + TIME '12:00', p_start + TIME '12:00');
    UPDATE sharely_core.rental SET status = 'ACTIVE' WHERE id = v_id;

    v_ret := p_start + p_days - 1 + p_late_days + TIME '18:00';
    INSERT INTO sharely_core.handover_act (rental_id, act_type, employee_id, point_id, completeness, created_at)
    VALUES (v_id, 'RETURN', p_employee, v_point, 'Полная комплектация', v_ret);
    UPDATE sharely_core.rental
    SET status = 'INSPECTION', actual_return_at = v_ret,
        penalty_amount = pg_temp.overdue_penalty(v_id, v_ret)
    WHERE id = v_id;

    INSERT INTO sharely_core.inspection (rental_id, technician_id, started_at)
    VALUES (v_id, p_tech, v_ret + INTERVAL '16 hours') RETURNING id INTO v_insp;
    IF p_damage IS NOT NULL THEN
        INSERT INTO sharely_core.damage_item (inspection_id, damage_price_id, photo_url, comment)
        VALUES (v_insp, p_damage, '/uploads/damage/' || v_insp || '.jpg', 'Зафиксировано при техосмотре');
    END IF;
    UPDATE sharely_core.inspection
    SET result = CASE WHEN p_damage IS NULL THEN 'OK' ELSE 'DAMAGED' END, sanitized = TRUE,
        finished_at = v_ret + INTERVAL '17 hours'
    WHERE id = v_insp;

    SELECT r.penalty_amount + COALESCE(SUM(d.amount), 0) INTO v_ded
    FROM sharely_core.rental AS r LEFT JOIN sharely_core.damage_item AS d ON d.inspection_id = v_insp
    WHERE r.id = v_id GROUP BY r.penalty_amount;
    v_refund := GREATEST(v_price.deposit_amount - v_ded, 0);
    IF v_refund > 0 THEN
        INSERT INTO sharely_payment.payment (rental_id, type, amount, status, refund_of_id, stripe_payment_id,
                                             idempotency_key, created_at)
        VALUES (v_id, 'REFUND', v_refund, 'SUCCEEDED', v_pay, 're_test_' || v_id, 'refund-' || v_id,
                v_ret + INTERVAL '18 hours');
    END IF;
    IF v_ded > v_price.deposit_amount THEN
        UPDATE sharely_core.client_profile SET debt = debt + v_ded - v_price.deposit_amount WHERE id = p_client;
    END IF;

    SELECT severity INTO v_sev FROM sharely_core.damage_price WHERE id = p_damage;
    IF p_late_days = 0 AND p_damage IS NULL THEN
        PERFORM pg_temp.add_rating(p_client, v_id, 'ON_TIME', 3, v_ret + INTERVAL '17 hours');
    END IF;
    IF p_late_days > 0 THEN
        PERFORM pg_temp.add_rating(p_client, v_id, 'OVERDUE', GREATEST(-5 * p_late_days, -20),
                                   v_ret + INTERVAL '17 hours');
    END IF;
    IF v_sev IS NOT NULL THEN
        PERFORM pg_temp.add_rating(p_client, v_id,
                CASE v_sev WHEN 'DIRT' THEN 'DIRT' WHEN 'MINOR' THEN 'MINOR_DAMAGE' ELSE 'MAJOR_DAMAGE' END,
                CASE v_sev WHEN 'DIRT' THEN -5 WHEN 'MINOR' THEN -10 ELSE -25 END, v_ret + INTERVAL '17 hours');
    END IF;
    UPDATE sharely_core.rental SET status = 'CLOSED' WHERE id = v_id;
    RETURN v_id;
END;
$$ LANGUAGE plpgsql;

SELECT pg_temp.add_rating(1, NULL, 'MANUAL', 30, NOW() - INTERVAL '59 days', 'Постоянный клиент пилотной версии сервиса');
SELECT pg_temp.add_rating(2, NULL, 'MANUAL', 10, NOW() - INTERVAL '59 days', 'Спор по удержанию решен в пользу клиента');

SELECT pg_temp.past_rental(1, 1,  CURRENT_DATE - 50, 3, 0, NULL, 3, 6);
SELECT pg_temp.past_rental(1, 14, CURRENT_DATE - 40, 2, 0, NULL, 3, 6);
SELECT pg_temp.past_rental(1, 19, CURRENT_DATE - 30, 4, 0, NULL, 3, 6);
SELECT pg_temp.past_rental(2, 3,  CURRENT_DATE - 45, 2, 0, NULL, 4, 6);
SELECT pg_temp.past_rental(2, 18, CURRENT_DATE - 35, 3, 1, NULL, 4, 6);
SELECT pg_temp.past_rental(3, 7,  CURRENT_DATE - 44, 5, 0, 2,    3, 6);
SELECT pg_temp.past_rental(3, 2,  CURRENT_DATE - 25, 2, 0, NULL, 3, 6);
SELECT pg_temp.past_rental(4, 12, CURRENT_DATE - 38, 3, 0, NULL, 5, 7);
SELECT pg_temp.past_rental(4, 21, CURRENT_DATE - 20, 4, 0, 1,    5, 7);
SELECT pg_temp.past_rental(5, 16, CURRENT_DATE - 33, 3, 2, 4,    5, 7);
SELECT pg_temp.past_rental(6, 9,  CURRENT_DATE - 28, 2, 0, NULL, 5, 7);
SELECT pg_temp.past_rental(6, 4,  CURRENT_DATE - 15, 3, 0, NULL, 5, 7);
SELECT pg_temp.past_rental(4, 13, CURRENT_DATE - 18, 4, 0, 5,    5, 7);

INSERT INTO sharely_rating.review (rental_id, score, text, hidden, created_at) VALUES
    (1,  5, 'Пылесос мощный, все насадки на месте, отмыли диван за вечер', FALSE, NOW() - INTERVAL '45 days'),
    (2,  5, 'Приставка в отличном состоянии, геймпады заряжены',           FALSE, NOW() - INTERVAL '37 days'),
    (3,  4, 'Проектор отличный, но тяжелый, лучше брать с доставкой',      FALSE, NOW() - INTERVAL '25 days'),
    (4,  5, 'Все понравилось, буду брать еще',                             FALSE, NOW() - INTERVAL '42 days'),
    (8,  4, 'Косилка нормальная, траву стрижет ровно',                     FALSE, NOW() - INTERVAL '34 days'),
    (10, 1, 'Ужасный сервис!!! ***',                                       TRUE,  NOW() - INTERVAL '28 days'),
    (10, 3, 'Приставка работала, но один геймпад был слабый',              FALSE, NOW() - INTERVAL '27 days'),
    (11, 5, 'Перфоратор как новый',                                        FALSE, NOW() - INTERVAL '25 days');

CREATE FUNCTION pg_temp.add_rental(p_id BIGINT, p_client BIGINT, p_unit BIGINT, p_start DATE, p_end DATE,
                                   p_status VARCHAR, p_code CHAR(6), p_created TIMESTAMPTZ,
                                   p_address VARCHAR DEFAULT NULL) RETURNS VOID AS $$
    INSERT INTO sharely_core.rental (id, client_id, unit_id, point_id, start_date, end_date, delivery_type,
                                     delivery_address, rent_amount, discount_percent, deposit_amount, status,
                                     pickup_code, created_at, expires_at)
    SELECT p_id, p_client, u.id, u.point_id, p_start, p_end,
           CASE WHEN p_address IS NULL THEN 'PICKUP' ELSE 'COURIER' END, p_address,
           p.rent_amount, p.discount_percent, p.deposit_amount, p_status, p_code, p_created,
           CASE WHEN p_status = 'AWAITING_PAYMENT' THEN p_created + INTERVAL '30 minutes' END
    FROM sharely_core.equipment_unit AS u,
         pg_temp.calc_price(p_client, u.model_id, p_start, p_end,
                                 CASE WHEN p_address IS NULL THEN 'PICKUP' ELSE 'COURIER' END) p
    WHERE u.id = p_unit;
$$ LANGUAGE sql;

SELECT pg_temp.add_rental(101, 1, 17, CURRENT_DATE - 2, CURRENT_DATE + 2, 'CONFIRMED', '204517', NOW() - INTERVAL '4 days');
INSERT INTO handover_act (rental_id, act_type, employee_id, point_id, completeness, client_confirmed_at, created_at)
VALUES (101, 'ISSUE', 3, 1, 'Шлем, 2 контроллера, зарядка', NOW() - INTERVAL '2 days', NOW() - INTERVAL '2 days');
UPDATE rental SET status = 'ACTIVE' WHERE id = 101;
UPDATE equipment_unit SET status = 'RENTED' WHERE id = 17;

SELECT pg_temp.add_rental(102, 5, 11, CURRENT_DATE - 6, CURRENT_DATE - 2, 'CONFIRMED', '558120',
                          NOW() - INTERVAL '8 days', 'Санкт-Петербург, ул. Ярослава Гашека, 6');
INSERT INTO handover_act (rental_id, act_type, employee_id, point_id, completeness, client_confirmed_at, created_at)
VALUES (102, 'ISSUE', 4, 2, 'Газонокосилка, травосборник', NOW() - INTERVAL '6 days', NOW() - INTERVAL '6 days');
UPDATE rental SET status = 'ACTIVE' WHERE id = 102;
UPDATE rental SET status = 'OVERDUE' WHERE id = 102;
UPDATE equipment_unit SET status = 'RENTED' WHERE id = 11;

SELECT pg_temp.add_rental(103, 3, 5, CURRENT_DATE - 3, CURRENT_DATE, 'CONFIRMED', '730914', NOW() - INTERVAL '5 days');
INSERT INTO handover_act (rental_id, act_type, employee_id, point_id, completeness, client_confirmed_at, created_at)
VALUES (103, 'ISSUE', 3, 1, 'Пароочиститель, 4 насадки', NOW() - INTERVAL '3 days', NOW() - INTERVAL '3 days');
UPDATE rental SET status = 'ACTIVE' WHERE id = 103;
INSERT INTO handover_act (rental_id, act_type, employee_id, point_id, completeness, comment, created_at)
VALUES (103, 'RETURN', 3, 1, 'Пароочиститель, 4 насадки', 'Бак не слит', NOW() - INTERVAL '1 hour');
UPDATE rental SET status = 'INSPECTION', actual_return_at = NOW() - INTERVAL '1 hour' WHERE id = 103;
UPDATE equipment_unit SET status = 'INSPECTION' WHERE id = 5;
INSERT INTO act_photo (act_id, url)
SELECT id, '/uploads/acts/' || id || '-' || n || '.jpg' FROM handover_act, GENERATE_SERIES(1, 2) AS n
WHERE rental_id IN (101, 102, 103);

SELECT pg_temp.add_rental(104, 2, 20, CURRENT_DATE + 3, CURRENT_DATE + 5, 'CONFIRMED', '119406', NOW() - INTERVAL '1 day');
SELECT pg_temp.add_rental(105, 6, 7, CURRENT_DATE + 1, CURRENT_DATE + 2, 'AWAITING_PAYMENT', '667201', NOW() - INTERVAL '10 minutes');
SELECT pg_temp.add_rental(106, 4, 8, CURRENT_DATE + 2, CURRENT_DATE + 4, 'CANCELLED', '341778', NOW() - INTERVAL '2 days');

SELECT pg_temp.add_rental(107, 1, 15, CURRENT_DATE - 12, CURRENT_DATE - 6, 'CONFIRMED', '882653', NOW() - INTERVAL '14 days');
INSERT INTO handover_act (rental_id, act_type, employee_id, point_id, completeness, client_confirmed_at, created_at)
VALUES (107, 'ISSUE', 3, 1, 'Приставка, 2 геймпада, кабели', NOW() - INTERVAL '12 days', NOW() - INTERVAL '12 days');
UPDATE rental SET status = 'ACTIVE' WHERE id = 107;

INSERT INTO sharely_payment.payment (rental_id, type, amount, status, stripe_payment_id, idempotency_key,
                                     card_last4, created_at)
SELECT id, 'RENT', rent_amount + deposit_amount + CASE WHEN delivery_type = 'COURIER' THEN 300 ELSE 0 END,
       CASE WHEN id = 105 THEN 'PENDING' ELSE 'SUCCEEDED' END,
       CASE WHEN id = 105 THEN NULL ELSE 'pi_test_' || id END, 'rent-' || id,
       CASE WHEN id = 105 THEN NULL ELSE LPAD((id * 37 % 10000)::TEXT, 4, '0') END, created_at
FROM rental WHERE id BETWEEN 101 AND 107;
INSERT INTO sharely_payment.payment (rental_id, type, amount, status, refund_of_id, stripe_payment_id,
                                     idempotency_key, created_at)
SELECT 106, 'REFUND', amount, 'SUCCEEDED', id, 're_test_106', 'refund-106', NOW() - INTERVAL '1 day'
FROM sharely_payment.payment WHERE idempotency_key = 'rent-106';

INSERT INTO buyout (rental_id, price, rent_credit, deposit_credit, status, created_at)
SELECT 107, price, rent_credit, deposit_credit, 'PAID', NOW() - INTERVAL '8 days' FROM pg_temp.buyout_quote(107);
INSERT INTO sharely_payment.payment (rental_id, type, amount, status, stripe_payment_id, idempotency_key,
                                     card_last4, created_at)
SELECT 107, 'BUYOUT', to_pay, 'SUCCEEDED', 'pi_test_107b', 'buyout-107', '4242', NOW() - INTERVAL '8 days'
FROM pg_temp.buyout_quote(107);
UPDATE rental SET status = 'CLOSED' WHERE id = 107;
UPDATE equipment_unit SET status = 'SOLD' WHERE id = 15;
SELECT pg_temp.add_rating(1, 107, 'BUYOUT', 3, NOW() - INTERVAL '8 days');

INSERT INTO transfer (unit_id, from_point_id, to_point_id, reason, created_by, created_at)
VALUES (24, 1, 2, 'MANUAL', 2, NOW() - INTERVAL '20 days');
UPDATE transfer SET status = 'SENT', sent_by = 3, sent_at = NOW() - INTERVAL '19 days' WHERE unit_id = 24;
UPDATE transfer SET status = 'RECEIVED', received_by = 4, received_at = NOW() - INTERVAL '19 days' + INTERVAL '3 hours'
WHERE unit_id = 24;
INSERT INTO transfer (unit_id, from_point_id, to_point_id, reason, created_by, created_at)
VALUES (21, 3, 1, 'MANUAL', 2, NOW() - INTERVAL '2 hours');

INSERT INTO sharely_notify.notification (user_id, channel, type, title, body, status, created_at, read_at) VALUES
    (8,  'EMAIL',   'BOOKING_CONFIRMED', 'Бронь подтверждена', 'Бронь №101 подтверждена, код получения 204517', 'SENT', NOW() - INTERVAL '4 days', NULL),
    (8,  'CABINET', 'BOOKING_CONFIRMED', 'Бронь подтверждена', 'Бронь №101 подтверждена, код получения 204517', 'READ', NOW() - INTERVAL '4 days', NOW() - INTERVAL '4 days'),
    (12, 'EMAIL',   'OVERDUE',           'Просрочка возврата', 'Срок аренды №102 закончился, верните оборудование', 'SENT', NOW() - INTERVAL '1 day', NULL),
    (12, 'CABINET', 'OVERDUE',           'Просрочка возврата', 'Срок аренды №102 закончился, верните оборудование', 'NEW',  NOW() - INTERVAL '1 day', NULL),
    (10, 'CABINET', 'RETURN_ACCEPTED',   'Оборудование принято', 'Залог по аренде №103 будет рассчитан в течение 24 часов', 'NEW', NOW() - INTERVAL '1 hour', NULL),
    (5,  'CABINET', 'TRANSFER_CREATED',  'Новое перемещение', 'Отправьте единицу SH-0021 в пункт Sharely Невский', 'NEW', NOW() - INTERVAL '2 hours', NULL),
    (4,  'CABINET', 'TRANSFER_CREATED',  'Новое перемещение', 'Ожидайте единицу SH-0024 из пункта Sharely Невский', 'READ', NOW() - INTERVAL '20 days', NOW() - INTERVAL '20 days');

INSERT INTO outbox_event (target, event_type, payload, status, attempts, created_at, sent_at) VALUES
    ('NOTIFY',  'BOOKING_CONFIRMED', '{"user_id": 8, "rental_id": 101}', 'SENT', 1, NOW() - INTERVAL '4 days', NOW() - INTERVAL '4 days'),
    ('PAYMENT', 'CREATE_PAYMENT',    '{"rental_id": 105, "amount": 7800}', 'SENT', 1, NOW() - INTERVAL '10 minutes', NOW() - INTERVAL '10 minutes'),
    ('NOTIFY',  'TRANSFER_CREATED',  '{"unit_id": 21, "from": 3, "to": 1}', 'NEW', 0, NOW() - INTERVAL '2 hours', NULL);

SELECT SETVAL('pickup_point_id_seq', (SELECT MAX(id) FROM pickup_point));
SELECT SETVAL('app_user_id_seq', (SELECT MAX(id) FROM app_user));
SELECT SETVAL('client_profile_id_seq', (SELECT MAX(id) FROM client_profile));
SELECT SETVAL('category_id_seq', (SELECT MAX(id) FROM category));
SELECT SETVAL('equipment_model_id_seq', (SELECT MAX(id) FROM equipment_model));
SELECT SETVAL('equipment_unit_id_seq', (SELECT MAX(id) FROM equipment_unit));
SELECT SETVAL('damage_price_id_seq', (SELECT MAX(id) FROM damage_price));
SELECT SETVAL('rental_id_seq', (SELECT MAX(id) FROM rental));

RESET search_path;
