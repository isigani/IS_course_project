#!/usr/bin/env bash
pkill -f 'sharely-.*\.jar' && echo "Остановлено" || echo "Запущенных сервисов нет"
