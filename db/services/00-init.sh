#!/bin/sh
# Запускается образом postgres один раз при первой инициализации тома (docker-entrypoint-initdb.d).
# Создает три базы — у каждого сервиса своя — и накатывает в них схемы из SQL_DIR.
# Во время инициализации сервер слушает только unix-сокет, поэтому psql вызывается без -h.
set -e
SQL_DIR=${SQL_DIR:-/sharely-sql}
cd "$SQL_DIR"
for svc in payment rating notify; do
    psql -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d postgres <<SQL
CREATE ROLE $svc LOGIN PASSWORD '$POSTGRES_PASSWORD';
CREATE DATABASE $svc OWNER $svc;
SQL
    psql -v ON_ERROR_STOP=1 -U "$svc" -d "$svc" -f "$svc.sql"
done
