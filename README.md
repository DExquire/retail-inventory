# Retail Inventory

Управление товарами и складскими остатками: CRUD, фильтр по категориям, поиск, пагинация, индикатор низкого остатка (reorder), статистика по стоимости запасов.

**Стек:** Vue 3 · TypeScript · Pinia · Vite (frontend) + Java 17 · Spring Boot 3.3 · Spring Data JPA · REST (backend). БД: H2 (dev) либо PostgreSQL + Flyway (profile `postgres`).

**Архитектура backend:** слои controller → service → repository, DTO + валидация, глобальная обработка ошибок (единый JSON `ApiError`), пагинация/сортировка/поиск, документация OpenAPI (Swagger UI), **Spring Security + JWT** (роли ADMIN/USER).

**Frontend UX:** тёмная/светлая тема (переключатель ☾/☀, сохраняется в `localStorage`) и локализация **EN/DE** (свой лёгкий i18n без зависимостей; выбор языка в шапке и на экране входа).

## Авторизация

Все эндпоинты `/api/products/**` защищены JWT. Чтение (`GET`) доступно любому вошедшему пользователю, запись (`POST/PUT/DELETE`) — только роли **ADMIN**.

Демо-аккаунты (создаются при старте):
- **admin / admin123** — полный доступ (создание/редактирование/удаление)
- **viewer / viewer123** — только просмотр

Поток: `POST /api/auth/login { username, password }` → `{ token, username, role }`; токен шлётся в заголовке `Authorization: Bearer <token>`. На фронте — экран логина, токен хранится в `localStorage`, кнопки записи скрыты для роли viewer.

## Движения товара (как в реальных CRM/ERP)

Остаток **не редактируется напрямую** — он меняется через журнал движений (аудит-трейл), как в SAP/Odoo/1С. Каждая операция — отдельная неизменяемая запись: тип, количество, остаток после, причина, время.

Типы: **SALE** (продажа, −), **WRITE_OFF** (списание, −), **RECEIPT** (приёмка, +), **RETURN** (возврат, +). Пересчёт остатка атомарный, уход в минус запрещён (400 «Not enough stock»).

- `POST /api/products/{id}/movements { type, quantity, reason }` — записать движение (роль ADMIN).
- `GET /api/products/{id}/movements` — история движений.

На фронте: кнопка **Stock** у товара открывает диалог операции + историю.

## Быстрый старт через Docker (всё одной командой) ⭐

Нужен только Docker-движок — подойдёт **OrbStack** (drop-in замена Docker Desktop).
```bash
cd retail-inventory
docker compose up --build
```
Поднимутся **PostgreSQL + backend + frontend**. Открой **http://localhost:8080** и войди (`admin / admin123` или `viewer / viewer123`).
- Frontend (nginx): http://localhost:8080
- Backend API / Swagger: http://localhost:8081/swagger-ui.html
- Остановить: `docker compose down` (добавь `-v`, чтобы стереть данные БД).

## Запуск вручную (dev)

Нужны **JDK 17+**, **Node 18+** и **Maven** (или открой `backend` в IntelliJ IDEA). Открой два терминала.

### 1. Backend (Spring Boot, порт 8081)

**Вариант A — без БД (dev, in-memory H2):**
```bash
cd retail-inventory/backend
mvn spring-boot:run
```
По умолчанию активен профиль `dev`: H2 в памяти, данные засеиваются автоматически.
- REST API: http://localhost:8081/api/products
- Swagger UI: http://localhost:8081/swagger-ui.html
- H2-консоль: http://localhost:8081/h2-console

**Вариант B — PostgreSQL + Flyway (профиль `postgres`):**
Нужен Docker-движок — подойдёт **OrbStack** (drop-in замена Docker Desktop) или сам Docker Desktop.
```bash
# 1) поднять Postgres в контейнере (из папки retail-inventory)
cd retail-inventory
docker compose up -d                       # OrbStack/Docker: контейнер retail-postgres на :5432

# 2) запустить backend на профиле postgres (из папки backend)
cd backend
SPRING_PROFILES_ACTIVE=postgres mvn spring-boot:run
```
Flyway сам создаст схему и засеет данные (`src/main/resources/db/migration`). Остановить БД: `docker compose down` (добавь `-v`, чтобы стереть том с данными).

> Параметры подключения можно переопределить переменными окружения: `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`.

### 2. Frontend (Vite dev-server, порт 5173)
```bash
cd retail-inventory/frontend
npm install
npm run dev
```
Открой http://localhost:5173 — Vite проксирует `/api` на бэкенд (8081).

## Тесты
```bash
cd backend && mvn test
```
- `ProductServiceImplTest` — модульные тесты бизнес-логики (Mockito).
- `ProductControllerTest` — MockMvc + Spring Security (401/403/201/валидация).
- `PostgresIntegrationTest` — интеграционный на **реальном PostgreSQL** через Testcontainers (проверяет Flyway-миграции и сид). Требует запущенного Docker (OrbStack).

## CI
`.github/workflows/ci.yml` — на каждый push/PR гоняет тесты бэкенда (`mvn verify`, с Docker для Testcontainers) и сборку фронтенда.

## Сборка production
```bash
cd backend  && mvn clean package     # jar в target/
cd frontend && npm run build         # статика в dist/
```
