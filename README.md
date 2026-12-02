# EventTix

Full-stack event ticketing platform built around interactive venue layouts, geospatial discovery, concurrency-safe ticket reservations, and Stripe Checkout payments.

## Key Features

- **Interactive Venue Layout Editor & Seat Map** — Venue managers design reusable 2D grid layouts (*subdivisions*) composed of **standing sections** (capacity-based) and **seated sections** (per-seat coordinates with auto-generated `A1..Z.., AA1..` or custom seat labels). The frontend editor supports freehand drag, Bresenham line drawing, circle/radius fill, single-step undo, overlap prevention, and Zod-validated `localStorage` draft persistence.
- **Geospatial Venue & Event Search** — Powered by PostgreSQL + PostGIS (`geography(Point, 4326)`, `GIST` index, `ST_DWithin` / `ST_Distance`). Search venues and events by city, title, organizer, date range, minimum capacity, minimum remaining tickets, and geographic radius with an interactive Leaflet / OpenStreetMap view and browser geolocation. Search filters debounce and sync to URL query params and `localStorage`.
- **Concurrency-Safe Cart & Reservations** — Tickets added to the cart (`IN_CART`) transition to timed reservations (`NOT_PAID`, 15 min) under `PESSIMISTIC_WRITE` locks on referenced events sorted by ID to prevent deadlocks and double-booking of seats or overselling standing sections.
- **Checkout, Stripe Payments & Reconciliation** — Provider-agnostic payment layer (`PaymentProvider` / `PaymentProviderRegistry`) with Stripe Checkout hosted sessions, idempotency keys, HMAC-SHA256 webhook signature verification, dynamic price-change detection (`TicketPriceMismatchException`), immutable `JSONB` billing snapshots, and automatic post-checkout & scheduled reconciliation (`OrderPaymentReconciler`, `ReservationCleanupTask`) for missed webhooks and expired sessions.
- **User Account, Orders & Billing Profiles** — Short-lived JWT access tokens kept strictly in memory (Redux Toolkit) paired with `httpOnly`, `Secure`, `SameSite=Strict` refresh token cookies tracked per `User-Agent` in PostgreSQL. Users manage saved billing addresses (with ISO country, postal code, `libphonenumber`, and company/Tax ID validation), filterable order history (`ET-XXXXXX`), and order/ticket details with QR entry tokens.
- **Contract-First Type Safety** — Backend OpenAPI 3 schemas (`springdoc-openapi`) are consumed by **Kubb** to auto-generate TypeScript types and Zod schemas on the frontend.

## Tech Stack

| Layer | Technologies |
|---|---|
| **Backend** | Java 25, Spring Boot 4.0.2 (Web MVC, Security, Data JPA, Validation, Scheduling), MapStruct 1.6, Lombok, JJWT 0.13, Stripe Java SDK, Google `libphonenumber`, SpringDoc OpenAPI |
| **Database** | PostgreSQL + PostGIS (`hibernate-spatial`), Flyway (`V1`–`V32`), `JSONB` grid & billing snapshots |
| **Frontend** | React 19, TypeScript 5.9, Vite 8, React Router 7, Redux Toolkit, TanStack Query 5, Axios, Tailwind CSS 4, shadcn/ui (Radix UI), Leaflet / `react-leaflet`, Zod 4, Immer, Motion, Kubb 5 |
| **Testing** | JUnit 5, Mockito, AssertJ, MockMvc, Testcontainers (`postgis/postgis`) |
| **Deployment** | Multi-stage Docker (`eclipse-temurin:25-jre`, `nginx:1.27-alpine`), GitHub Actions (CI/CD + GHCR), Azure Container Apps, Azure Database for PostgreSQL |

## Architecture Overview

### Repository Structure

```text
EventTix/
├── backend/                     # Spring Boot API (package-by-feature)
│   └── src/main/java/com/eventtix/
│       ├── user/                # Auth, JWT, refresh tokens, /users/me & billing CRUD
│       ├── location/            # Venues, managers, PostGIS geometry & distance search
│       ├── locationSectionSubdivision/  # Grid layouts, seated/standing sections, seats
│       ├── event/               # Events, organizers, per-section pricing & filtering
│       ├── ticket/              # Cart, pessimistic-locked reservations, availability
│       ├── order/               # Checkout orchestration, order history, cleanup scheduler
│       ├── orderBillingDetails/ # Billing profiles, snapshots, custom address validators
│       ├── payment/             # PaymentProvider abstraction, Stripe, webhooks, reconciler
│       └── generic/             # SecurityConfig, GlobalExceptionHandler, Money, DbSeeder
└── frontend/                    # React + TypeScript SPA
    └── src/
        ├── components/          # UI primitives (shadcn/ui), grid editor, maps, orders, cart
        ├── pages/               # Route views (Events, Event, Locations, Location, Cart, Checkout, Profile, OrderDetails)
        ├── hooks/               # Debounced URL/localStorage filters, grid selection, cart
        ├── lib/                 # Axios refresh interceptors, TanStack Query API layer, Zod schemas
        ├── store/               # In-memory Redux auth slice & layout editor contexts
        └── generated/api/       # Auto-generated Kubb OpenAPI TypeScript types & Zod schemas
```

### Core Architectural Patterns

- **Modular Security (`HttpSecurityCustomizer`)**: Each backend feature module registers its own URL authorization rules, collected centrally by `SecurityConfig`.
- **Unified Error Contract (`FriendlyException` → `ErrorDto`)**: Domain exceptions carry their HTTP status and user-safe message; validation errors return `{ error, errors: { field: [...] } }` and bind directly to frontend form inputs.
- **Exact Monetary Arithmetic (`Money`)**: All prices and discounts use `BigDecimal` (scale 2, `HALF_UP`) on the backend and integer minor units (cents) for client-side cart/order totals.
- **Database-First with Flyway**: All schema definitions, PostGIS extensions/indexes, and lookup table seeds live in `backend/src/main/resources/db/migration/`.

## API Summary

Interactive Swagger UI is available locally at `http://localhost:8080/swagger-ui.html` (OpenAPI spec at `/v3/api-docs`).

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/users`, `/users/login` | Public | Register account, log in (access token + refresh cookie) |
| `POST` | `/users/refresh-token`, `/users/refresh-token/logout` | Refresh Cookie | Rotate access token, revoke refresh token & log out |
| `GET` | `/users/me` | Authenticated | Current user info |
| `GET/POST/PUT/DELETE/PATCH` | `/users/me/billing-details/**` | Authenticated | Billing profiles CRUD & set default |
| `GET` | `/locations`, `/locations/{id}` | Public | Geospatial venue search & venue details |
| `POST` | `/locations` | Authenticated | Create venue (creator becomes manager) |
| `POST` | `/locations/{id}/events` | Organizer Member | Create event with section pricing |
| `GET/POST` | `/location-section-subdivisions/**` | Public / Manager | Fetch subdivision layouts & seat maps; create layout |
| `GET` | `/events`, `/events/{id}` | Public | Filterable event search & event details with availability |
| `GET/POST` | `/tickets/cart`, `/tickets/add-to-cart`, `/tickets/cart/reservation`, `/tickets/cart/{id}` | Authenticated | View cart, add ticket, reserve cart (15 min), remove ticket |
| `POST` | `/orders/checkout` | Authenticated | Create `PENDING` order & Stripe Checkout URL |
| `GET` | `/orders`, `/orders/{id}`, `/orders/by-session/{sessionId}` | Authenticated | Filterable order history, order details, post-checkout reconciliation |
| `POST` | `/payments/webhook/{provider}` | Public (Signed) | Payment provider webhook endpoint (e.g. `/payments/webhook/stripe`) |

## Getting Started (Local Development)

### Prerequisites

- **Java 25** (JDK)
- **Node.js 22+** & npm
- **Docker** (for PostGIS database and Testcontainers integration tests)
- **Stripe account** (Test mode API key + webhook signing secret via Stripe CLI)

### 1. Start PostgreSQL with PostGIS

Run a local PostGIS container matching the default `application.yaml` settings (`localhost:5433`, database `eventtix`):

```bash
docker run -d --name eventtix-db \
  -e POSTGRES_DB=eventtix \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=admin \
  -p 5433:5432 \
  postgis/postgis:17-3.5
```

### 2. Configure & Run the Backend

Create `backend/.env` based on `backend/.env.example`:

```env
JWT_SECRET=replace-with-a-random-string-of-at-least-32-characters
STRIPE_SECRET_KEY=sk_test_...
STRIPE_WEBHOOK_SECRET=whsec_...
```

Start the Spring Boot application with the `dev` profile (automatically runs Flyway migrations and seeds sample data via `DbSeeder`):

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

*(Optional)* Forward Stripe webhooks locally with the Stripe CLI:

```bash
stripe listen --forward-to localhost:8080/payments/webhook/stripe
```

#### Seeded Accounts (`dev` profile)

When starting against an empty database with the `dev` profile, `DbSeeder` creates sample venues (*Silesian Stadium* with Concert & Match layouts), organizers, events, orders, and two accounts:

| Role | Username | Password |
|---|---|---|
| `ADMIN` | `admin` | `Admin123!` |
| `USER` | `user` | `User123!` |

### 3. Configure & Run the Frontend

Create `frontend/.env` based on `frontend/.env.example`:

```env
VITE_API_URL=http://localhost:8080
```

Install dependencies and start Vite alongside the Kubb OpenAPI watcher:

```bash
cd frontend
npm install
npm run dev
```

The app will be available at `http://localhost:5173`.

#### Useful Frontend Scripts

- `npm run dev` — Starts Vite dev server and `kubb generate --watch` concurrently.
- `npm run generate` — Regenerates `src/generated/api/` TypeScript types and Zod schemas from the running backend's OpenAPI spec.
- `npm run build` — Runs `tsc -b && vite build`.
- `npm run lint` — Runs ESLint.

## Testing

Backend tests include unit tests (`SeatTest`, `LocationServiceTest`, `StripePaymentProviderWebhookTest`) and full integration tests backed by **Testcontainers (`postgis/postgis`)** covering authentication flows, event creation, layout validation, multi-threaded concurrent ticket reservations, checkout, webhooks, expiration cleanup, and payment reconciliation.

Ensure Docker is running, then execute:

```bash
cd backend
./mvnw test
```

## Production Deployment

The application is designed for containerized deployment (e.g., **Azure Container Apps** + **Azure Database for PostgreSQL Flexible Server** with `POSTGIS` enabled):

- **Backend**: Multi-stage build (`maven:3-eclipse-temurin-25` → `eclipse-temurin:25-jre`) configured with `-XX:MaxRAMPercentage=75` and `SPRING_PROFILES_ACTIVE=prod`.
- **Frontend**: Multi-stage build (`node:22-alpine` → `nginx:1.27-alpine`) built with `VITE_API_URL=/api`. Nginx serves static SPA assets with `try_files` fallback and reverse-proxies `/api/*` to the internal backend service via `nginx.conf.template` (`BACKEND_URL`), eliminating cross-origin issues and preserving `SameSite=Strict` refresh cookies.

### Required Production Environment Variables (Backend)

| Variable | Description |
|---|---|
| `SPRING_DATASOURCE_URL` | PostgreSQL JDBC URL (e.g., `jdbc:postgresql://<host>:5432/eventtix?sslmode=require`) |
| `SPRING_DATASOURCE_USERNAME` | Database username |
| `SPRING_DATASOURCE_PASSWORD` | Database password |
| `JWT_SECRET` | Secret key for signing JWT tokens (min. 32 ASCII characters) |
| `STRIPE_SECRET_KEY` | Stripe API secret key |
| `STRIPE_WEBHOOK_SECRET` | Stripe webhook signing secret (`https://<domain>/api/payments/webhook/stripe`) |
| `SPRING_FRONTEND_URL` | Public frontend origin (used for CORS and Stripe redirect URLs) |

## Roadmap

- Event lifecycle management (`PATCH /events/{id}/status`), hiding non-`ACTIVE` events from public search, and organizer management panel
- User-initiated cancellation of `PENDING` orders and automated Stripe refunds for late payments or cancelled events
- Layout editing, duplication, and community layout proposals with manager approval
- Observability stack (Spring Actuator, Micrometer, Prometheus, Grafana)
- High-concurrency scaling & event-driven extensions: Redis (event caching, rate limiting, TTL-based reservations with Lua scripts) and Apache Kafka (Transactional Outbox + dedicated notification service with PDF/QR ticket generation)