# TiffinFlow — Project State

**Project:** TiffinFlow – Tiffin Service Management System
**Current Milestone:** M0 – Environment Setup & Project Skeleton
**Current Phase:** M0 – Technical work completed; final acceptance pending
**Repository:** `tiffinflow`
**Repository URL:** https://github.com/Parth-2110/tiffinflow
**Current Branch:** `develop`
**Last Updated:** 11 December 2026

---

## 1. Project Overview

TiffinFlow is a mobile-first web application for managing a home-based tiffin service serving approximately 30–40 customers.

The application will provide two interfaces:

- Customer Interface
- Admin / Owner Dashboard

Core capabilities include customer registration, daily menu management, order management, delivery tracking, monthly billing, manual payment recording, customer statements and kitchen reports.

Customers will not see prices, bills or payment information. Billing and payment management are owner-only functions.

The application is being developed as a Modular Monolith.

## 2. Approved Technology Stack

The following technology stack has been approved for the project. Installation and implementation status is tracked separately.

### Backend
- Java 25
- Spring Boot 4.2.0
- Maven
- Spring Web
- Spring Data JPA / Hibernate
- Spring Security
- JWT Authentication
- Jakarta Bean Validation
- Flyway

### Database
- PostgreSQL 18.7

### Frontend
- React
- Vite
- TypeScript
- React Router
- Tailwind CSS
- Axios

### Testing
- JUnit 5
- Mockito
- Spring Boot testing support
- Testcontainers

### Development Tools
- IntelliJ IDEA
- Git and GitHub
- Docker Desktop
- Docker Compose

## 3. Development Environment

| Component | Verified Version / Configuration |
|---|---|
| Operating System | Windows 11 |
| Java | 25.0.2 |
| Maven | 3.9.16 |
| Node.js | 24.20.0 |
| npm | 11.19.0 |
| Spring Boot | 4.2.0 |
| PostgreSQL | 18.7 |
| Vite | 7.3.8 |
| React | 19.3.1 |
| TypeScript | 6.0.3 |
| React Router | 8.5.4 |
| Backend Port | 8081 |
| Frontend Development Port | 5173 |
| Database | `tiffinflow_db` |
| Database User | `tiffinflow_user` |
| Database Host | `localhost` |
| Database Port | 5432 |
| Timezone | Asia/Kolkata |
| Currency | INR |

Database credentials are supplied through the `TIFFINFLOW_DB_PASSWORD` environment variable. They must never be committed to Git.

## 4. Repository Structure

Current high-level repository structure:

```text
TiffinFlow/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   └── test/
│   ├── mvnw
│   ├── mvnw.cmd
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── assets/
│   │   ├── lib/
│   │   └── pages/
│   ├── public/
│   ├── package.json
│   └── package-lock.json
├── docker/
├── docs/
│   └── milestones/
├── .gitignore
├── README.md
└── LICENSE
```

The repository structure will expand as implementation progresses.

## 5. Milestone Progress

| Milestone Task | Status |
|---|---|
| M0.1 – Project Initialization | Completed |
| M0.2 – Git and GitHub | Completed |
| M0.3 – Backend Initialization | Completed |
| M0.4 – Frontend Initialization | Completed |
| M0.5 – PostgreSQL Configuration | Completed |
| M0.6 – Docker Preparation | Readiness checked; implementation deferred |
| M0.7 – Project Documentation | Initial documentation completed; final closure updates in progress |
| M0.8 – Final Verification | Technical verification completed; final acceptance pending |

M0 technical work is complete. Final milestone closure awaits documentation review, handoff preparation and explicit user acceptance.

## 6. Backend Progress

### Completed foundation

- Spring Boot backend project generated.
- Java 25 configured.
- Maven configured.
- Backend package root: `com.tiffinflow`.
- PostgreSQL datasource configured.
- Flyway enabled.
- Initial Flyway migration created and executed.
- Backend successfully started on port 8081.
- Basic backend tests executed successfully.
- Basic health endpoint implemented.
- Initial public/protected endpoint security rules configured.

### Health endpoint

File:

`backend/src/main/java/com/tiffinflow/common/health/HealthController.java`

Endpoint:

`GET /api/v1/health`

Verified response: HTTP 200 with application name and status `UP`.

The health endpoint is publicly accessible. Other requests require authentication under the current basic security configuration.

This is only an initial security foundation. JWT authentication and actual customer/admin authorization have not yet been implemented.

### Initial database migration

Migration file:

`backend/src/main/resources/db/migration/V1__create_foundation_tables.sql`

The migration creates:

- `customer`
- `admin`
- `business_settings`

Flyway also maintains its own `flyway_schema_history` table.

The migration was verified in PostgreSQL with version 1 and success status `true`.

Remaining application tables will be introduced through subsequent migrations as database design and implementation progress.

### Backend verification

- `mvn -B -ntp clean compile` – successful.
- `mvn -B -ntp test` – successful.
- Test result: 1 test, 0 failures, 0 errors, 0 skipped.
- The basic test configuration uses an in-memory H2 database.
- PostgreSQL migration execution was verified separately.

## 7. Frontend Progress

### Completed foundation

- React + Vite project generated.
- TypeScript configured.
- React Router installed and configured.
- Tailwind CSS v4 installed and integrated through its Vite plugin.
- Axios installed.
- Central Axios client created at `src/lib/api.ts`.
- TypeScript Vite environment definitions created at `src/vite-env.d.ts`.
- Initial login, customer dashboard, admin dashboard and not-found placeholder pages created.
- Application routes configured.
- Frontend development server successfully started.
- Production build, lint and dependency audit verified.

### API client

File:

`frontend/src/lib/api.ts`

The shared Axios client currently uses:

- Base URL from `VITE_API_BASE_URL`, with a local backend URL fallback.
- Backend API prefix `/api/v1`.
- Request timeout of 10 seconds.
- JSON content-type header.

JWT token handling and authentication interceptors remain future implementation work.

### Frontend verification

- `npm.cmd run build` – successful.
- `npm.cmd run lint` – successful.
- `npm.cmd audit` – 0 vulnerabilities.

The login and dashboard pages are placeholders. Actual application functionality, reusable business components, authentication flows and API integration have not yet been implemented.

An npm install-script approval warning for `esbuild` was observed during dependency installation. No manual approval has been recorded. Builds and audits completed successfully.

## 8. Database Configuration

Development database:

- Database name: `tiffinflow_db`
- Application role: `tiffinflow_user`
- Host: `localhost`
- Port: `5432`

The application uses PostgreSQL locally on Windows.

Hibernate schema management is configured with:

`spring.jpa.hibernate.ddl-auto=validate`

Flyway is responsible for database schema migrations.

The database password is not stored directly in the application properties file.

Verified:

- PostgreSQL Windows service is running.
- Application database role can connect.
- Current database and user are correct.
- Flyway V1 migration is recorded successfully.

## 9. Docker Strategy

Docker Desktop, Docker Engine and Docker Compose have been installed and verified.

**Approved decision:** Defer Dockerfile and Docker Compose implementation until deployment preparation.

For current development:

- PostgreSQL runs locally on Windows.
- Backend runs locally through IntelliJ IDEA.
- Frontend runs locally through the Vite development server.
- No application containers are being used yet.

## 10. Important Approved Business Rules

- Meal slots: BREAKFAST, LUNCH and DINNER.
- One menu per date and meal slot.
- Customers do not see prices, bills or payment information.
- One order per customer per menu.
- The owner can stop taking orders.
- Eligible orders can be edited or cancelled.
- Customer comments are stored exactly as submitted.
- Delivery statuses: NOT_DELIVERED and DELIVERED.
- Flat number is copied onto an order as a snapshot when the order is placed.
- Historical order prices are preserved through snapshots.
- An order must never be billed twice.
- Partial payments and advance payments are supported.
- Manual payment methods: CASH, UPI and OTHER.
- The owner can reset a customer's PIN.
- Customers can access only their own permitted customer and order information.
- Billing, payment records and financial reports are restricted to the owner/admin.
- Admin has full management access.

### V1 Exclusions

- No WhatsApp integration.
- No AI features.
- No online payment gateway.
- No customer-facing bills or price visibility.

These business rules must not be changed without discussion and approval.

## 11. Git Repository and Branch Status

The private GitHub repository is:

`https://github.com/Parth-2110/tiffinflow`

The approved branch strategy is:

- `main` — stable, verified code.
- `develop` — integration branch for ongoing development.
- `feature/...` — branches for individual development tasks, created from `develop`.

Both `main` and `develop` have been created and pushed to GitHub.

At the branch verification checkpoint on 11 December 2026:

- Current working branch: `develop`.
- Local `main` tracks `origin/main`.
- Local `develop` tracks `origin/develop`.
- Both branches pointed to commit `fbd950a` (`docs: finalize M0 project documentation`).
- The working tree was clean.
- The remote branches were synchronized.

Application foundation commit:

- `43baf90` — `feat: complete initial application foundation`

Documentation commit:

- `fbd950a` — `docs: finalize M0 project documentation`

The initial database migration was also committed and pushed earlier.

The final M0 closure documentation will be committed on `develop`. The `main` branch remains the stable M0 baseline until the next planned integration.

## 12. Remaining Work and Deferred Scope

### M0 verification and finalization

The following M0 activities have been completed:

- Project documentation reviewed and updated.
- Backend build and tests verified.
- Frontend lint and production build verified.
- Backend runtime and health endpoint verified.
- PostgreSQL connectivity and Flyway V1 migration verified.
- Docker readiness checked; implementation deferred by approved decision.
- Application changes committed and pushed.
- Documentation changes committed and pushed.
- `develop` branch created, pushed and verified.
- Working tree and remote tracking verified.

The final handoff and explicit user acceptance remain part of M0 closure.

### Deferred implementation work

The following work belongs to subsequent milestones and is not a blocker for M0:

- Complete backend business modules and APIs.
- JWT authentication and complete authorization.
- Customer registration and PIN-based login workflows.
- Menu management and customer ordering.
- Billing, payment recording and advance-credit allocation.
- Reports and PDF/Excel exports.
- Complete frontend customer and admin workflows.
- Testcontainers-based integration testing.
- Dockerfiles and Docker Compose configuration, deferred until deployment preparation.

### Accepted design items still requiring future decisions

- Menu-to-catalog-item selection representation.
- Advance-credit allocation and payment allocation history.
- Audit-log event structure.
- Foreign-key deletion and update policies.
- Idempotency-key scope and retention.
- Hosting provider, backup schedule and responsibility for hosting costs.

These items must be addressed in the relevant future design or implementation milestones. They must not be represented as implemented.

---

**Document status:** M0 technical and setup work completed; final acceptance pending.

**Last Updated:** 11 December 2026

## 12. Development Workflow

- Work on one small task at a time.
- Explain the purpose of each implementation step.
- Provide exact Windows PowerShell commands and working directories.
- Verify changes before moving forward.
- Use Conventional Commits.
- Never commit credentials or secrets.
- Keep this document updated whenever meaningful project progress occurs.
- Treat committed project documentation as the shared source of truth across milestone conversations.

---

**Document status:** M0 technical work completed; final closure documentation in progress.
**M0 status:** Awaiting final handoff and explicit user acceptance.