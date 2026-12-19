#!/usr/bin/env bash
set -u
cd "$(dirname "$0")"

ENV_FILE="$HOME/sharely.env"

if [ ! -f "$ENV_FILE" ]; then
    echo "Создаю $ENV_FILE с новыми секретами"
    umask 077
    {
        echo "export DB_URL=jdbc:postgresql://pg:5432/studs"
        echo "export DB_USER=$(id -un)"
        echo "export DB_PASSWORD="
        echo "export JWT_SECRET=$(openssl rand -base64 48 | tr -d '\n')"
        echo "export PASSPORT_KEY=$(openssl rand -base64 32 | tr -d '\n')"
    } > "$ENV_FILE"
    chmod 600 "$ENV_FILE"
fi
. "$ENV_FILE"

if pgrep -f 'sharely-.*\.jar' > /dev/null; then
    echo "Сервисы уже запущены. Остановите их: ./stop.sh"
    exit 1
fi

unset _JAVA_OPTIONS
JVM_COMMON="-XX:+UseSerialGC -XX:CICompilerCount=2 -Xss256k"
JAVA_OPTS_CORE="$JVM_COMMON -Xmx384m -XX:MaxMetaspaceSize=128m"
JAVA_OPTS_SVC="$JVM_COMMON -Xmx160m -XX:MaxMetaspaceSize=96m"

echo "Запускаю sharely-core (порт 19080)"
nohup java $JAVA_OPTS_CORE -jar sharely-core-1.0.0.jar > core.log 2>&1 &

for i in $(seq 1 60); do
    if grep -q '"message":"Started CoreApplication' core.log 2>/dev/null; then
        echo "Ядро поднялось за $((i * 2)) с"
        break
    fi
    if ! pgrep -f 'sharely-core-.*\.jar' > /dev/null; then
        echo "Ядро упало, последние строки core.log:"
        tail -n 20 core.log
        exit 1
    fi
    sleep 2
done

for svc in payment rating notify; do
    echo "Запускаю sharely-$svc"
    nohup java $JAVA_OPTS_SVC -jar "sharely-$svc-1.0.0.jar" > "$svc.log" 2>&1 &
    sleep 10
done

sleep 15
echo "--- Процессы (RSS в КБ) ---"
ps -U "$(id -un)" -o pid,rss,command | grep '[s]harely-.*\.jar'
echo "--- Порты ---"
sockstat -4l | grep -E ':1908[0-3]' || echo "порты не слушаются, смотрите *.log"
