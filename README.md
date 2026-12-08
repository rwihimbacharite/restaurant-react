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
- Register and authenticate users, with passwords hashed at rest.
- Manage reservation statuses and dining tables from the administrator dashboard.
- Keep restaurant settings, tables, reservations, and users in PostgreSQL through Spring Data JPA repositories.
