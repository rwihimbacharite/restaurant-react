# The Reserve

A React restaurant-reservation app with a Spring Boot REST API and PostgreSQL persistence. The application is organized into separate `frontend/` and `backend/` projects.

## Requirements

- Java 21
- Maven 3.9+
- Node.js 20.19+ or 22.12+
- PostgreSQL 14+

## Database and administrator setup

The backend reads local settings from `backend/.env`. Create it from the example:

```powershell
Copy-Item backend\.env.example backend\.env
```

Edit `backend/.env` and set `DB_PASSWORD` and `APP_ADMIN_PASSWORD` to values for your environment. The example uses the database `restaurant reservation` and PostgreSQL role `manager`, matching the original local setup. The administrator email defaults to `admin@thereserve.com`; its account is created on the first successful backend startup. Passwords are stored as BCrypt hashes.

If you need to create the database and role, run the following in `psql` as a PostgreSQL administrator, replacing the example password:

```sql
CREATE ROLE manager WITH LOGIN PASSWORD 'replace-with-your-postgres-password';
CREATE DATABASE "restaurant reservation" OWNER manager;
```

If the role or database already exists, do not run the corresponding create statement again; update the local `.env` values instead. Hibernate creates or updates the application's tables on startup.
The application stores its tables in a dedicated `restaurant_app` schema, leaving any pre-existing public-schema tables untouched.

## Run locally

Start the backend from a terminal:

```powershell
Set-Location backend
mvn spring-boot:run
```

Start the frontend from a second terminal:

```powershell
Set-Location frontend
npm install
npm run dev
```

Open `http://localhost:5173`. Vite proxies `/api` requests to the backend at `http://localhost:8080`.

## Verify

Run the backend integration tests using an in-memory H2 database:

```powershell
Set-Location backend
mvn test
```

Build the frontend:

```powershell
Set-Location frontend
npm run build
```

## API features

- Create, read, modify, and cancel reservations; validate hours, time slots, party sizes, and table availability.
- Register, sign in/out, and manage customer profiles, favorites, reservation history, password changes, and account deletion; passwords are BCrypt-hashed.
- Protect administrator endpoints by role using server sessions, CSRF tokens, and a 30-minute session timeout.
- Route customers to the home page after sign-in; provide hosts with a reservation/check-in dashboard and managers with additional table-operation and reporting controls.
- Let guests book and manage their reservations using an unguessable confirmation code.
- Enforce a one-hour minimum booking lead time, a 60-day booking window, two-hour table occupancy, and database table locks during assignment.
- Search restaurant names/cuisines and sort by rating; manage reservation statuses and dining-table capacity from the administrator dashboard.
- Keep restaurant settings, tables, reservations, and users in PostgreSQL through Spring Data JPA repositories.

## Detailed architecture

The detailed architecture documentation covers the runtime component diagram, React route and state responsibilities, Spring MVC/controller-service-repository layers, security and authorization boundaries, domain entities, persistence behavior, request flows, and local/test/deployment variants. See [PROJECT_DOCUMENTATION.md](docs/PROJECT_DOCUMENTATION.md#3-system-architecture).

## Test and evidence

Run the backend integration suite and frontend build:

```powershell
mvn -f backend\pom.xml test
npm run build --prefix frontend
```

Run full browser journeys (Playwright Chromium) using an isolated in-memory H2 database:

```powershell
npm run test:e2e --prefix frontend
```

The E2E suite starts its own test-only backend on port `8081` and frontend on port `5174`; it does not use or alter the PostgreSQL data. Passing-flow and failed-login screenshots are saved to `screenshots/`. Playwright also saves screenshots and traces under `frontend/test-results/` when a test fails.

The completed student testing report, PDF, detailed test records, and runtime-validation summary are in `testing-report/`. The report includes both successful-flow screenshots and screenshots from the initial failed test run.

## MVP scope and limitations

The current MVP covers local account management, basic restaurant search, guest/account booking, availability, confirmation-code access, and administrator table/reservation operations. Email/SMS verification, password reset delivery, social sign-in, notifications, waitlist management, payment processing, reviews, advanced floor plans, exports, external integrations, and production-scale service-level targets are not connected or verified. The restaurant catalog remains application data rather than a manager-configurable multi-branch catalog. The backend session cookie must be served over HTTPS in production; configure `SESSION_COOKIE_SECURE=true` behind TLS.

## Detailed project documentation

See [PROJECT_DOCUMENTATION.md](docs/PROJECT_DOCUMENTATION.md) for the complete project guide, including architecture, role-based workflows, configuration options, API overview, testing, and an interface screenshot catalog.
