# Sharely

Веб-сервис аренды вещей, которые нужны редко (инструмент, техника для уборки, туризм, развлечения, садовая техника) с пунктами выдачи, доставкой курьером, динамическим залогом от уровня доверия, техосмотром и возможностью выкупа.

Продакшен: https://sharely.k3s.dc.lysmux.dev

## Технологический стек

- **Backend:** Java 17, Spring Boot 3.4.5, Spring Web, Spring Data JPA (Hibernate), Spring Security, Bean Validation, Spring Mail, Springdoc OpenAPI (Swagger UI), Lombok, Maven.
- **Межсервисное взаимодействие:** gRPC (Protobuf 3 over HTTP/2, `grpc-netty-shaded`), паттерн Transactional Outbox, сервисные JWT-токены (`ROLE_SERVICE`) в gRPC-метаданных.
- **Frontend:** React 18, React Router 6, Vite, адаптивная вёрстка (desktop + mobile), без тяжёлых UI-фреймворков.
- **Базы данных:** PostgreSQL (изолированная БД на каждый микросервис — паттерн *Database-per-Service*), PgBouncer в кластере, версионируемые SQL-миграции.
- **Инфраструктура и DevOps:** Kubernetes (`k3s`), Gateway API (`HTTPRoute` / `kgateway`), Nginx (`nginx-unprivileged`) как reverse-proxy, `autossh` для двустороннего SSH-туннеля до Helios, Docker / BuildKit, GitLab CI, Argo CD (GitOps), HashiCorp Vault + External Secrets Operator, Gmail SMTP.
- **Тестирование:** JUnit 5, Spring Boot Test (`MockMvc`), `io.zonky.test:embedded-postgres` (интеграционные тесты на реальном PostgreSQL без внешних зависимостей).

## Архитектура

Система построена по микросервисной архитектуре с чётким разделением доменов и баз данных:

- **`sharely-core`** — основное ядро: каталог моделей и категорий, календарь доступности, бронирование с резервом на 20 минут, жизненный цикл аренды (выдача/приём по 6-значным кодам), пункты выдачи, очная проверка паспорта, техосмотр, выкуп, перераспределение вещей между пунктами, управление ролями и пользователями.
- **`sharely-payment`** — платёжный сервис: создание и проведение платежей (`RENT`, `DEBT`, `BUYOUT`), возвраты залогов, учёт задолженностей. Реализована абстракция платёжного шлюза (`EmulatedPaymentGateway` для демонстрации и `StripePaymentGateway` с поддержкой Stripe Checkout и вебхуков).
- **`sharely-rating`** — сервис репутации: пересчёт рейтинга клиента по событиям аренды (своевременный возврат, просрочка, повреждения), назначение уровней доверия (снижают залог и дают скидку) и отзывы по моделям.
- **`sharely-notify`** — сервис уведомлений: хранение уведомлений для личного кабинета и отправка реальных e-mail через SMTP (коды подтверждения почты, сброс пароля, уведомления по арендам).
- **`sharely-common`** — общий модуль: JWT-аутентификация (HS256), единый формат ошибок (RFC 7807 `ProblemDetail`), структурированное JSON-логирование, gRPC-контракты (`events.proto`), сервер/клиент событий и базовые CRUD-абстракции.
- **`frontend`** — единое SPA-приложение для клиентов и сотрудников (каталог, оформление брони, личный кабинет, панель выдачи/приёма/техосмотра/управления каталогом).

### Ключевые архитектурные решения

1. **Единая точка входа через Nginx reverse-proxy (без отдельного gateway-сервиса).**
   Nginx отдаёт статику React-приложения и проксирует API по префиксам (`/api/payments` → `payment`, `/api/rating`, `/api/reviews` → `rating`, `/api/notifications`, `/api/cabinet` → `notify`, остальные `/api/*` → `core`). Внутренний путь `/api/events` закрыт на уровне Nginx (`403 Forbidden`) и недоступен снаружи.
2. **Гарантированная доставка событий (Transactional Outbox + gRPC).**
   Бизнес-операции в `sharely-core` сохраняют доменное изменение и запись в таблице `outbox_events` в одной транзакции БД. Фоновый диспетчер отправляет события в `payment`, `rating` и `notify` по **gRPC (Protobuf / HTTP/2)** с ретраями и экспоненциальным backoff; на принимающей стороне работает идемпотентность через таблицу `processed_events`.
3. **Безопасность и ролевая модель.**
   Используется stateless JWT-авторизация (HS256) с 5 ролями: `CLIENT`, `EMPLOYEE`, `TECHNICIAN`, `MANAGER`, `ADMIN`. Реализованы бизнес-правила безопасности: до очной проверки паспорта клиенту доступны только модели базового класса `A` и самовывоз; одноразовые коды подтверждения почты хранятся в виде SHA-256 хэшей с ограничением TTL и числа попыток.
4. **Database-per-Service.**
   Каждый микросервис работает со своей независимой БД PostgreSQL (`studs` на Helios для `core`, отдельные базы `sharely_payment`, `sharely_rating`, `sharely_notify` в кластере k3s) — сервисы не читают чужие таблицы напрямую.

## Схема развёртывания

Используется гибридная схема: ядро размещено на учебном сервере **Helios**, а вспомогательные микросервисы, фронтенд и балансировка — в кластере **Kubernetes (k3s)**.

```text
Браузер / Мобильное устройство
            │ HTTPS
            ▼
    k3s Ingress (HTTPRoute)
            │
            ▼
   frontend (Nginx reverse-proxy)
      ├── /api/payments*      ──► sharely-payment (k3s) ──► PostgreSQL (sharely_payment)
      ├── /api/rating*, ...   ──► sharely-rating  (k3s) ──► PostgreSQL (sharely_rating)
      ├── /api/notifications* ──► sharely-notify  (k3s) ──► PostgreSQL (sharely_notify) + Gmail SMTP
      └── /api/*              ──► helios-tunnel (autossh)
                                        │ SSH-туннель (HTTP :19080 + gRPC :19090–19093)
                                        ▼
                                  Helios (ITMO)
                                  sharely-core ──► PostgreSQL (studs)
```

- **Helios (`se.ifmo.ru`):** работает только `sharely-core` (HTTP `:19080`, gRPC `:19090`) со своей базой PostgreSQL.
- **Кластер k3s:** развёрнуты `frontend`, `sharely-payment`, `sharely-rating`, `sharely-notify` и под `helios-tunnel` (`autossh`), поддерживающий двусторонний проброс портов HTTP и gRPC между кластером и Helios.
- **CI/CD и секреты:** при пуше в GitLab автоматически собираются Docker-образы через BuildKit, обновляются теги в GitOps-репозитории и **Argo CD** раскатывает изменения в k3s. Пароли, JWT-ключ, SMTP-пароль и SSH-ключи хранятся в **HashiCorp Vault** и синхронизируются в Kubernetes через `ExternalSecret`.

## Структура репозитория

- `backend/` — многомодульный Maven-проект (`sharely-common`, `sharely-core`, `sharely-payment`, `sharely-rating`, `sharely-notify`), `Dockerfile` и `.gitlab-ci.yml`.
- `frontend/` — React/Vite-приложение, `nginx.conf.template`, `Dockerfile`, изображения каталога (`public/uploads/models/`).
- `db/` — SQL-скрипты и миграции (`V1`–`V6` для ядра и `services/` для остальных микросервисов).
- `deploy/` — скрипты запуска на Helios (`start.sh`, `stop.sh`) и манифесты для k3s/Argo CD (`deploy/k3s/`).
- `docs/` — проектная документация.

## Локальный запуск и тесты

Прогон всех интеграционных и модульных тестов бэкенда (поднимается встроенный `embedded-postgres`, внешняя БД не нужна):

```bash
cd backend
mvn test
```

Локальный запуск фронтенда:

```bash
cd frontend
npm install
npm run dev
```
