# Развертывание Sharely

Система состоит из четырех Spring Boot приложений и одной базы PostgreSQL:

| Модуль          | Порт  | Схема БД          |
|-----------------|-------|-------------------|
| sharely-core    | 19080 | `sharely_core`    |
| sharely-payment | 19081 | `sharely_payment` |
| sharely-rating  | 19082 | `sharely_rating`  |
| sharely-notify  | 19083 | `sharely_notify`  |

Нужны Java 17+, Maven 3.9+ и PostgreSQL 14+ (на helios уже есть).

## 1. Сборка

```bash
cd backend
mvn clean package
```

JAR-файлы появятся в `backend/sharely-*/target/sharely-*-1.0.0.jar`. Если тесты не нужны, добавьте `-DskipTests`
(тесты поднимают встроенный PostgreSQL и идут несколько минут).

## 2. База данных

Схему создает Flyway при старте **ядра**: миграции `db/V1__create.sql` … `db/V5__repair_dispute_reports.sql`
упакованы в JAR ядра. Остальные сервисы миграции не запускают, поэтому ядро стартует первым.

История миграций хранится в таблице `public.sharely_schema_history`.

Если база уже создавалась старыми скриптами (`install.sql` или ручной запуск без Flyway), перед первым запуском
ядра ее нужно очистить, иначе Flyway упадет на `CREATE SCHEMA`:

```bash
psql -h pg -d studs -f db/00_drop.sql
```

`00_drop.sql` удаляет четыре схемы и таблицу истории Flyway. Все данные пропадут, тестовые данные снова зальет
миграция V3.

Для ручной установки без приложения (например, чтобы проверить SQL) остается `psql -f db/install.sql`. Но после
этого Flyway таблицу истории не найдет, поэтому перед запуском ядра снова выполните `00_drop.sql`.

## 3. Переменные окружения

Общие для всех четырех приложений:

| Переменная     | Пример                                  | Назначение                                        |
|----------------|-----------------------------------------|---------------------------------------------------|
| `DB_URL`       | `jdbc:postgresql://pg:5432/studs`       | Адрес базы                                        |
| `DB_USER`      | `s123456`                               | Пользователь БД                                   |
| `DB_PASSWORD`  | —                                       | Пароль БД (из `~/.pgpass`)                        |
| `JWT_SECRET`   | строка не короче 32 байт                | Общий ключ подписи токенов, **одинаковый** во всех |
| `JWT_TTL`      | `1h`                                    | Срок жизни токена                                 |
| `CORS_ORIGINS` | `http://localhost:5173`                 | Адрес фронтенда                                   |
| `PORT`         | `19080`                                 | Переопределить порт, если стандартный занят        |

Только для ядра:

| Переменная     | Назначение                                                                                      |
|----------------|-------------------------------------------------------------------------------------------------|
| `PASSPORT_KEY` | 32 байта в base64, ключ шифрования паспортов. Без него ядро не стартует. Потеря ключа = потеря паспортов |
| `PAYMENT_URL`, `RATING_URL`, `NOTIFY_URL` | Адреса сервисов, по умолчанию `http://localhost:1908x`              |

Только для сервиса платежей:

| Переменная               | Назначение                                                        |
|--------------------------|-------------------------------------------------------------------|
| `STRIPE_SECRET_KEY`      | Тестовый ключ `sk_test_…`. Ключи `sk_live_` сервис не принимает    |
| `STRIPE_PUBLISHABLE_KEY` | `pk_test_…`                                                       |
| `STRIPE_WEBHOOK_SECRET`  | `whsec_…`, если настроен вебхук                                   |

Без ключа Stripe сервис платежей работает с эмулятором платежей.

Сгенерировать ключи:

```bash
openssl rand -base64 48   # JWT_SECRET
openssl rand -base64 32   # PASSPORT_KEY
```

Секреты удобно держать в файле с правами 600 и подключать перед запуском:

```bash
cat > ~/sharely.env <<'EOF'
export DB_URL=jdbc:postgresql://pg:5432/studs
export DB_USER=s123456
export DB_PASSWORD=...
export JWT_SECRET=...
export PASSPORT_KEY=...
EOF
chmod 600 ~/sharely.env
```

## 4. Запуск на helios

Память ограничена (N006): ядро до 384 МБ, каждый сервис до 128 МБ.

```bash
source ~/sharely.env
cd ~/sharely
nohup java -Xmx384m -jar sharely-core-1.0.0.jar    > core.log    2>&1 &
sleep 40
nohup java -Xmx128m -jar sharely-payment-1.0.0.jar > payment.log 2>&1 &
nohup java -Xmx128m -jar sharely-rating-1.0.0.jar  > rating.log  2>&1 &
nohup java -Xmx128m -jar sharely-notify-1.0.0.jar  > notify.log  2>&1 &
```

Журналы пишутся в формате JSON, по одной строке на событие. Проверить, что ядро поднялось и миграции применились:

```bash
grep -m1 '"Started' core.log
psql -h pg -d studs -c 'SELECT version, description, success FROM public.sharely_schema_history ORDER BY installed_rank'
```

Ядро доставляет события в сервисы через `outbox_event`. Если сервис еще не поднят, событие повторится позже,
поэтому порядок запуска сервисов после ядра не важен.

Чтобы обратиться к приложению с локальной машины, пробросьте порт:

```bash
ssh -L 19080:localhost:19080 s123456@helios.cs.ifmo.ru -p 2222
```

## 5. Остановка и обновление

```bash
pkill -f 'sharely-.*\.jar'
```

Новую версию достаточно собрать и перезапустить: Flyway применит только новые миграции. Уже примененные файлы
миграций менять нельзя — Flyway сверяет контрольные суммы и откажется стартовать.

## 6. Тестовые учетные записи

Пароль у всех пользователей из V3 — `sharely2026`.

| Роль          | Почта                                  |
|---------------|----------------------------------------|
| Администратор | `admin@sharely.ru`                     |
| Менеджер      | `manager@sharely.ru`                   |
| Сотрудники    | `ivanov@`, `petrova@`, `sidorov@sharely.ru` |
| Техники       | `volkov@`, `orlova@sharely.ru`         |
| Клиент        | `ilya.novikov@gmail.com`               |
