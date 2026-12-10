# TiffinFlow — Project State

**Project:** TiffinFlow – Tiffin Service Management System
**Current Milestone:** M0 – Environment Setup & Project Skeleton
**Current Phase:** M0.7 – Project Documentation
**Repository:** `tiffinflow`
**Default Branch:** `main`

---

## 1. Project Overview

TiffinFlow is a mobile-first web application for managing a home-based tiffin service serving approximately 30–40 customers.

The application will provide two interfaces:

- Customer Interface
- Admin / Owner Dashboard

Core capabilities include customer registration, daily menu management, order management, delivery tracking, monthly billing, manual payments, customer statements and kitchen reports.

The application is being developed as a Modular Monolith.

## 2. Approved Technology Stack

### Backend
- Java 25
- Spring Boot 4.2.0
- Maven 3.9.16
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
| PostgreSQL | 18.7 |
| Backend Port | 8081 |
| Database | `tiffinflow_db` |
| Database User | `tiffinflow_user` |
| Database Host | `localhost` |
| Database Port | 5432 |
| Timezone | Asia/Kolkata |
| Currency | INR |

Database credentials are supplied through the `TIFFINFLOW_DB_PASSWORD` environment variable. They must never be committed to Git.

## 4. Repository Structure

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

This is the initial repository structure. It will be expanded as development progresses.

## 5. Milestone Progress

| Milestone Task | Status |
|---|---|
| M0.1 – Project Initialization | Completed |
| M0.2 – Git and GitHub | Completed |
| M0.3 – Backend Initialization | Completed |
| M0.4 – Frontend Initialization | Completed |
| M0.5 – PostgreSQL Configuration | Completed |
| M0.6 – Docker Preparation | Readiness checked; implementation deferred |
| M0.7 – Project Documentation | In Progress |
| M0.8 – Final Verification | Pending |

M0 is not yet complete.

## 6. Backend Progress

- Spring Boot backend project generated.
- Java 25 configured.
- Maven configured.
- Backend package root: `com.tiffinflow`.
- PostgreSQL datasource configured.
- Flyway enabled.
- Initial Flyway migration created and executed.
- Backend successfully started on port 8081.
- Basic backend tests executed successfully.

### Initial Database Migration

Migration file:

`backend/src/main/resources/db/migration/V1__create_foundation_tables.sql`

The migration creates:

- `customer`
- `admin`
- `business_settings`

Flyway also maintains its own `flyway_schema_history` table.

The remaining application tables will be introduced through subsequent migrations as the database design is implemented.

## 7. Frontend Progress

- React + Vite project generated.
- TypeScript configured.
- npm dependencies installed.
- Frontend development server successfully started.
- Initial Vite production build succeeded.
- ESLint check succeeded.

Further frontend architecture, routing, styling, reusable components and application layouts remain to be implemented.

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

The database password is not stored in the application properties file.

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
- Customers do not see prices.
- One order per customer per menu.
- The owner can stop taking orders.
- Eligible orders can be edited or cancelled.
- Customer comments are stored exactly as submitted.
- Delivery statuses: NOT_DELIVERED and DELIVERED.
- Historical order prices are preserved through snapshots.
- An order must never be billed twice.
- Partial payments and advance payments are supported.
- Manual payment methods: CASH, UPI and OTHER.
- Customers can access only their own information.
- Admin has full management access.

### V1 Exclusions

- No WhatsApp integration.
- No AI features.
- No online payment gateway.

These business rules must not be changed without discussion and approval.

## 11. Git and Version Control

GitHub repository:

`https://github.com/Parth-2110/tiffinflow`

Current branch: `main`

The following verified commits were created during initial setup:

- `907ce8d` – chore: initialize TiffinFlow repository
- `f8de4e1` – feat(backend): initialize Spring Boot backend
- `52b78f4` – feat(frontend): initialize React TypeScript frontend
- `32a7ba9` – chore(database): configure PostgreSQL connection

The initial database migration was also committed and pushed. Its commit hash has not been recorded in this document.

Always verify the actual latest commit before recording it.

## 12. Pending Work

### Remaining M0.7
- Create `PROJECT_STATE.md`.
- Create `ARCHITECTURE.md`.
- Create `BUSINESS_REQUIREMENTS.md`.
- Create `DATABASE_DESIGN.md`.
- Create `DECISIONS.md`.
- Update the root `README.md`.
- Add milestone documentation.

### M0.8 – Final Verification
- Verify Git repository and branch status.
- Verify backend build and tests.
- Verify backend startup.
- Verify the health endpoint.
- Verify frontend build and startup.
- Verify PostgreSQL connectivity.
- Verify Flyway migration execution.
- Record Docker readiness and the approved deferred implementation approach.
- Verify documentation.
- Prepare the final M0 handoff.

## 13. Development Workflow

- Work on one small task at a time.
- Explain the purpose of each implementation step.
- Provide exact Windows PowerShell commands and working directories.
- Verify changes before moving forward.
- Use Conventional Commits.
- Never commit credentials or secrets.
- Keep this document updated whenever meaningful project progress occurs.

---

**Last updated:** 10 December 2026
**Document status:** Initial project-state record – M0.7
