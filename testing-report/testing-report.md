# Software Testing Report

**Project:** The Reserve Restaurant Table Reservation System  
**Test date:** 2026-12-10  
**Environment:** Windows, Java 21.0.8, Spring Boot 3.4.5, H2 in-memory database, Node.js frontend, Playwright Chromium

## Test Summary

| Test layer | Tests | Passed | Failed | Skipped | Result |
|---|---:|---:|---:|---:|---|
| Spring Boot integration | 10 | 10 | 0 | 0 | Passed |
| Playwright end-to-end | 4 | 4 | 0 | 0 | Passed |
| Frontend production build | 1 | 1 | 0 | 0 | Passed |

## Backend Integration Tests

The command `mvn -f backend/pom.xml test` completed successfully with H2 databases isolated for each test class.

| Test class | Tests | Failures | Errors |
|---|---:|---:|---:|
| AccountApiIntegrationTest | 1 | 0 | 0 |
| AdminSessionIntegrationTest | 1 | 0 | 0 |
| ReservationApiIntegrationTest | 8 | 0 | 0 |

The suite validates account operations, administrator session protection, reservation creation, availability, modification/cancellation, confirmation-code access, and administrative reservation behavior.

## Playwright End-to-End Tests

The command `npm run test:e2e --prefix frontend` completed successfully using 4 Chromium journeys.

1. Customer profile, favorites, and reservation-history journey.
2. Admin session protection and table-management journey.
3. Restaurant/cuisine discovery and guest booking journey.
4. Failed-login feedback and failure-state capture journey.

## Frontend Build

The command `npm run build --prefix frontend` completed successfully. Vite built 35 modules and produced the production assets under `frontend/dist/`.

## Evidence

- Backend Surefire reports: `backend/target/surefire-reports/`
- Playwright HTML report: `frontend/playwright-report/index.html`
- Browser screenshots: `screenshots/`
- Production frontend build: `frontend/dist/`

## Current Validation Verdict

**Passed.** Backend integration tests, Playwright browser journeys, and the frontend production build all succeeded in the latest run. External payment gateways, SMS/email providers, calendar providers, and other third-party integrations remain deployment integrations rather than simulated application behavior.
