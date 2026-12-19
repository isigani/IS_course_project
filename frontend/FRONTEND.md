# Фронтенд Sharely: подключение к бэкенду

Страницы из макета теперь берут данные из API всех четырех сервисов, а не из захардкоженного текста.

## Запуск

```bash
cd frontend
npm install
npm run dev          # http://localhost:5173
```

Бэкенд должен быть запущен (см. `docs/DEPLOY.md`). Dev-сервер Vite проксирует запросы по сервисам:

| Префикс | Сервис | Порт по умолчанию |
|---|---|---|
| `/api/payments` | sharely-payment | 19081 |
| `/api/rating`, `/api/reviews`, `/api/rating-events` | sharely-rating | 19082 |
| `/api/cabinet`, `/api/notifications` | sharely-notify | 19083 |
| остальное `/api` | sharely-core | 19080 |

Если бэкенд на helios, пробросьте все четыре порта (`ssh -L 19080:localhost:19080 -L 19081:... -L 19082:... -L 19083:...`)
или задайте адреса в `frontend/.env.local`: `CORE_URL=`, `PAYMENT_URL=`, `RATING_URL=`, `NOTIFY_URL=`.

## Что где

- `src/api.js` — все запросы к API, токен JWT в `localStorage`, форматирование сумм и дат.
- `src/auth.jsx` — вход/выход, текущий пользователь, `RequireAuth` для закрытых страниц (и `staff` — только сотрудники).
- `vite.config.js` — прокси по сервисам.

## Сценарии

**Клиент.** `/register` → код из письма (`/signup-code`) → каталог `/` → категория `/category?id=` (фильтры: даты,
цена, пункт, сортировка, поиск) → модель `/model?id=` (календарь занятости, расчет цены `POST /api/bookings/quote`) →
способ получения `/checkout-receive` (создание брони `POST /api/bookings`) → оплата `/checkout-pay?rental=` → `/booked`.
Дальше «Мои аренды» `/rentals`, карточка аренды `/order-booking?id=` с отменой, продлением, выкупом, возвратом курьером,
отзывом и спором по залогу. Также уведомления, профиль, паспорт, рейтинг/уровень доверия, история платежей.

**Сотрудник** (роли EMPLOYEE/TECHNICIAN/MANAGER/ADMIN): после входа открывается `/staff-issue` — выдача по коду,
прием `/staff-accept`, техосмотр `/staff-inspect` (очередь, повреждения по прейскуранту, расчет залога), вещи `/staff-items`.

## Оплата и Stripe

`GET /api/payments/gateway` говорит, в каком режиме сервис платежей:

- `stripe-test` (заданы `STRIPE_SECRET_KEY`/`STRIPE_PUBLISHABLE_KEY`) — кнопка «Оплатить через Stripe» вызывает новый
  `POST /api/payments/{id}/checkout-session` и **перекидывает клиента на страницу оплаты Stripe Checkout**.
  Тестовая карта `4242 4242 4242 4242`, любой будущий срок и CVC. После оплаты Stripe возвращает на
  `/booked?id=…&payment=…`, фронт вызывает `/sync`, и ядро подтверждает бронь (оно само видит оплаченный платеж).
  При отмене Stripe возвращает обратно на страницу оплаты.
- `emulator` — кнопки «тестовая Visa» / «отказ банка» через `POST /api/payments/{id}/test-confirm`.

### Что поменялось в бэкенде (sharely-payment)

- `PaymentGateway.checkoutSession(...)` + реализация в `StripePaymentGateway` через Stripe Checkout Session
  (`mode=payment`, сумма и описание аренды, metadata `payment_id`/`rental_id`/`type`).
- Пока клиент не заплатил, в `payment.stripe_payment_id` лежит id сессии `cs_…`; `retrieve()` по `cs_…` достает сессию
  и, когда у нее появился PaymentIntent, возвращает его — сервис сам заменит `cs_…` на `pi_…`.
- Вебхук теперь понимает и события `checkout.session.*` (на дашборде Stripe добавьте `checkout.session.completed`).
- Новый эндпоинт `POST /api/payments/{id}/checkout-session` с телом `{ successUrl, cancelUrl }`,
  открыт для авторизованных в `PaymentSecurityRules`. Старые `/checkout` и `/test-confirm` работают как раньше.
- В эмуляторе страница Stripe недоступна — эндпоинт вернет ошибку, фронт в этом режиме ее и не вызывает.

Платеж за аренду создается сервисом payment асинхронно (через outbox ядра), поэтому страница оплаты несколько секунд
ждет его появления в `/api/payments/my`.

## Что осталось статичным

Справочные страницы «Помощь», статьи и карта — в бэкенде для них нет API. Подтверждение по СМС из макета заменено
подтверждением e-mail кодом, как это реализовано на бэкенде.
