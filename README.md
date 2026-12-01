# Sharely

Сервис аренды вещей, которые нужны редко: пароочистители, моющие пылесосы, VR-шлемы и другое.

Курсовая работа по дисциплине «Информационные системы», Университет ИТМО, группа P3307.
Авторы: Румянцева Виктория, Радченко Алина.

## Структура

```
db/         скрипты PostgreSQL: создание, индексы, тестовые данные, проверки
backend/    серверная часть на Spring Boot
frontend/   клиентская часть на React
```

### backend

Maven-проект из пяти модулей:

| Модуль | Назначение | Схема БД | Порт |
|---|---|---|---|
| sharely-common | общие классы: обработка ошибок, JSON-логи | | |
| sharely-core | ядро: пользователи, каталог, единицы, аренды, акты, техосмотр | sharely_core | 19080 |
| sharely-payment | платежи | sharely_payment | 19081 |
| sharely-rating | события рейтинга и отзывы | sharely_rating | 19082 |
| sharely-notify | уведомления | sharely_notify | 19083 |

Каждый сервис устроен по слоям: контроллер, сервис, репозиторий, БД.
Общая логика CRUD вынесена в `sharely-common` (`CrudController`, `CrudService`, `EntityRepository`),
поэтому для таблицы достаточно сущности, DTO, короткого сервиса и контроллера.
Для каждой таблицы есть CRUD по адресу `/api/...`. У таблиц с составным ключом id в адресе
пишется через дефис, например `/api/stock-norms/3-7`.

### frontend

React + Vite + React Router. Сейчас это макет: все страницы сверстаны, но пока не обращаются к серверу.
Список всех страниц открывается по адресу `/map`.

## Запуск

База данных (PostgreSQL 16):

```
cd db
psql -d studs -f install.sql
```

Сервер (Java 17, Maven):

```
cd backend
mvn package
DB_USER=... DB_PASSWORD=... java -jar sharely-core/target/sharely-core-1.0.0.jar
```

Остальные сервисы запускаются так же. Адрес базы задается переменной `DB_URL`,
по умолчанию `jdbc:postgresql://localhost:5432/studs`.

Клиент (Node.js 20 или новее):

```
cd frontend
npm install
npm run dev
```

Сайт откроется на http://localhost:5173.
