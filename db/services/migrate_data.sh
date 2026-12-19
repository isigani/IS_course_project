#!/bin/sh
# Перенос уже накопленных данных из общей базы на helios в отдельные базы сервисов.
# Запускать один раз, ПОСЛЕ создания баз (00-init.sh) и ДО первого запуска сервисов.
#   CORE="host=localhost port=15432 dbname=studs user=s123456"   (pg на helios, проброшенный по ssh -L 15432:pg:5432)
#   SVC_HOST=localhost SVC_PORT=5432 PGPASSWORD=... ./migrate_data.sh
set -eu
: "${CORE:?укажите строку подключения к базе ядра}"
SVC_HOST=${SVC_HOST:-localhost}
SVC_PORT=${SVC_PORT:-5432}

copy() {  # copy <база сервиса> <SELECT в ядре> <таблица(колонки) в сервисе>
    psql "$CORE" -v ON_ERROR_STOP=1 -c "\\copy ($2) TO STDOUT" |
        psql -h "$SVC_HOST" -p "$SVC_PORT" -U "$1" -d "$1" -v ON_ERROR_STOP=1 -c "\\copy $3 FROM STDIN"
}

copy payment "SELECT id, rental_id, type, amount, status, refund_of_id, stripe_payment_id, idempotency_key, card_last4, created_at FROM payment ORDER BY id" \
     "payment (id, rental_id, type, amount, status, refund_of_id, stripe_payment_id, idempotency_key, card_last4, created_at)"
copy payment "SELECT r.id, cp.user_id FROM rental r JOIN client_profile cp ON cp.id = r.client_id" "rental_owner (rental_id, user_id)"

copy rating "SELECT id, user_id, rating, booking_blocked_until FROM client_profile" "client_rating (client_id, user_id, rating, booking_blocked_until)"
copy rating "SELECT id, client_id, status = 'CLOSED' FROM rental" "rental_client (rental_id, client_id, closed)"
copy rating "SELECT id, client_id, rental_id, event_type, delta, rating_after, comment, created_at FROM rating_event ORDER BY id" \
     "rating_event (id, client_id, rental_id, event_type, delta, rating_after, comment, created_at)"
copy rating "SELECT id, rental_id, score, text, hidden, created_at FROM review ORDER BY id" "review (id, rental_id, score, text, hidden, created_at)"

copy notify "SELECT id, user_id, channel, type, title, body, status, created_at, read_at FROM notification ORDER BY id" \
     "notification (id, user_id, channel, type, title, body, status, created_at, read_at)"

# блокировка и роль пользователей — чтобы сервисы сразу отклоняли токены уже заблокированных
for db in payment rating notify; do
    copy $db "SELECT id, role, blocked FROM app_user" "user_state (user_id, role, blocked)"
done

# сдвигаем последовательности после явной вставки id
for t in payment:payment rating:rating_event rating:review notify:notification; do
    db=${t%%:*}; tbl=${t#*:}
    psql -h "$SVC_HOST" -p "$SVC_PORT" -U "$db" -d "$db" -v ON_ERROR_STOP=1 \
        -c "SELECT setval(pg_get_serial_sequence('$tbl', 'id'), COALESCE(MAX(id), 1)) FROM $tbl"
done
echo "Готово"
