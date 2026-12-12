# Software Testing Report

**Project:** The Reserve Restaurant Table Reservation System
**Test date:** 2026-12-12
**Environment:** Windows, Java 21.0.8, Spring Boot 3.4.5, H2 in-memory database, Node.js, Playwright Chromium

## Test Summary

| Test layer | Tests | Passed | Failed | Skipped | Result |
|---|---:|---:|---:|---:|---|
| Spring Boot integration | 10 | 10 | 0 | 0 | Passed |
| Playwright end-to-end | 6 | 6 | 0 | 0 | Passed |
| Frontend production build | 1 | 1 | 0 | 0 | Passed |

## Backend Integration Tests

The final command `mvn -q -f backend/pom.xml clean test` completed successfully against isolated H2 databases.

| Test class | Tests | Failures | Errors |
|---|---:|---:|---:|
| AccountApiIntegrationTest | 1 | 0 | 0 |
| AdminSessionIntegrationTest | 1 | 0 | 0 |
| ReservationApiIntegrationTest | 8 | 0 | 0 |
| **Total** | **10** | **0** | **0** |

Coverage includes accounts and sessions, reservation lifecycle, validation and availability, reservation holds, restaurant-scoped staff operations, review creation, and reservation reports. Waitlist functionality and its API have been removed. The startup SQL removes the legacy `restaurant_app.waitlist_entries` table and its records.

## Playwright End-to-End Tests

The final command `npm run test:e2e --prefix frontend` completed successfully with 6 Chromium journeys:

1. Customer profile, favorites, reservation history, and login navigation.
2. Admin route protection, table management, staff creation, and reporting.
3. Restaurant discovery and guest booking.
4. Invalid-login feedback.
5. Role-specific host and manager dashboards, including a restaurant-assigned manager.
6. Availability display for full and available slots, with no waitlist controls.

## Frontend Build

The command `npm run build --prefix frontend` completed successfully. Vite built 36 modules.

## Failures Observed and Resolutions

| Failure | Resolution | Final result |
|---|---|---|
| Admin test expected 6 tables after multi-restaurant seeding created 30 plus one test-created table. | Updated expected count to 31. | Backend suite passed 10/10. |
| An earlier browser fixture left an admin-created eligible table free, so its availability assumption was incorrect. | The fixture dynamically reserved eligible tables. That waitlist scenario was later replaced by availability-only coverage after the feature was removed. | Current browser suite passed 6/6. |
| A backend run encountered a corrupted stale `.class` file (`ClassFormatError`). | Clean generated Maven outputs and rebuild with `mvn clean test`. | Clean backend suite passed 10/10. |

No failures remain in the final validation runs.

## Evidence

- Backend Surefire reports: `backend/target/surefire-reports/`
- Playwright HTML report: `frontend/playwright-report/index.html`
- Browser screenshots: `screenshots/`
- Production frontend build: `frontend/dist/`

## Validation Verdict

**Passed for the tested application scope.** Backend integration tests (10/10), browser journeys (6/6), and the production frontend build succeeded. PostgreSQL-specific behavior, performance/load, external integrations, and complete production readiness were not verified.
