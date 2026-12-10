# TiffinFlow — Milestone 0: Project Setup and Initialization

## 1. Milestone Overview

**Milestone:** M0 — Project Setup and Initialization
**Project:** TiffinFlow
**Status:** In Progress
**Technology baseline:** Java 25, Spring Boot 4.2.0, PostgreSQL 18.7, React and TypeScript

### Objective

Establish the development foundation for TiffinFlow before beginning business-feature implementation.

M0 covers project initialization, version control, backend and frontend scaffolding, PostgreSQL connectivity, Docker readiness and project documentation.

M0 is not complete until the remaining verification tasks have been performed and documented.

## 2. M0 Task Summary

| Task | Description | Status |
|---|---|---|
| M0.1 | Project initialization and technology decisions | Completed |
| M0.2 | Git and GitHub setup | Completed |
| M0.3 | Backend initialization | Completed with pending verification items |
| M0.4 | Frontend initialization | Completed with pending configuration items |
| M0.5 | PostgreSQL configuration and initial migration | Completed |
| M0.6 | Docker preparation | Readiness checked; implementation deferred by decision |
| M0.7 | Project documentation | In Progress |
| M0.8 | Final verification | Pending |

## 3. M0.1 — Project Initialization

**Status:** Completed

The project requirements, architecture and technology decisions were reviewed and approved.

Approved architecture:

- Modular Monolith.
- Single Spring Boot backend application.
- React and TypeScript frontend.
- PostgreSQL relational database.
- REST API with `/api/v1` prefix.

Approved technology versions and tools:

- Java 25.0.2.
- Spring Boot 4.2.0.
- Maven 3.9.16.
- PostgreSQL 18.7.
- Node.js 24.20.0.
- npm 11.19.0.
- Git and GitHub.
- IntelliJ IDEA.
- Docker Desktop for future containerization.

The project naming conventions were established.

The user approved TypeScript for the frontend.

## 4. M0.2 — Git and GitHub Setup

**Status:** Completed

### Repository

GitHub repository:

https://github.com/Parth-2110/tiffinflow

Repository visibility: Private.

Local project directory:

`C:\TiffinFlow`

The Git repository was initialized and connected to the GitHub remote.

The root project structure was created:

```text
TiffinFlow/
├── backend/
├── frontend/
├── docker/
├── docs/
│   └── milestones/
├── .gitignore
├── README.md
└── LICENSE
```

The MIT License was added.

### Git configuration

Configured identity:

- Name: Parth Chaudhari
- Email: parthchaudhari3227@gmail.com

Other configuration:

- `core.autocrlf=true`
- Primary working branch: `main`

### Verified commit history

| Commit | Description |
|---|---|
| `907ce8d` | `chore: initialize TiffinFlow repository` |
| `f8de4e1` | `feat(backend): initialize Spring Boot backend` |
| `52b78f4` | `feat(frontend): initialize React TypeScript frontend` |
| `32a7ba9` | `chore(database): configure PostgreSQL connection` |

The commits above are verified historical commits. The exact commit hash for the initial Flyway migration was not recorded in this handoff.

The `develop` branch and a formal feature-branch workflow remain to be verified or established if required.

## 5. M0.3 — Backend Initialization

**Status:** Completed with pending verification items

### Backend project

The Spring Boot backend was generated using Spring Initializr.

Configuration:

| Setting | Value |
|---|---|
| Project | Maven |
| Language | Java |
| Java version | 25 |
| Spring Boot | 4.2.0 |
| Group ID | `com.tiffinflow` |
| Artifact ID | `tiffinflow-backend` |
| Base package | `com.tiffinflow` |

Backend location:

`C:\TiffinFlow\backend`

### Dependencies

Initial dependencies include:

- Spring Data JPA.
- Flyway.
- Spring Security.
- Jakarta Bean Validation.
- Spring Web MVC.
- PostgreSQL driver.
- Spring Boot DevTools.
- Spring Boot test dependencies.
- H2 test database.

### Maven configuration

- Maven Wrapper: 3.10.2.
- Global Maven: 3.9.16.
- IntelliJ Maven home configured to use global Maven 3.9.16.

### Backend application

Main application class:

`backend/src/main/java/com/tiffinflow/TiffinflowBackendApplication.java`

Test class:

`backend/src/test/java/com/tiffinflow/TiffinflowBackendApplicationTests.java`

Test database configuration:

`backend/src/test/resources/application.properties`

H2 is used for basic tests. Flyway is disabled in the basic H2 test configuration.

### Build and test verification

Verified:

- Maven validation succeeded.
- Backend compilation succeeded.
- Backend test execution succeeded.
- One basic test passed with no failures or errors.

The backend was successfully started from IntelliJ.

Verified application port:

`8081`

The database connection and Flyway configuration were also exercised during startup.

### Pending backend work

The following original M0 objectives have not yet been completed or verified:

- Dedicated health endpoint.
- Final modular package structure.
- Explicit API health verification.
- Complete verification of all planned backend configuration.

These items must be addressed during M0.8 or explicitly carried forward with documented approval.

## 6. M0.4 — Frontend Initialization

**Status:** Completed with pending configuration items

### Frontend project

The frontend was generated using Vite.

Location:

`C:\TiffinFlow\frontend`

Configuration:

- React.
- TypeScript.
- Vite.
- npm package name: `tiffinflow-frontend`.

Verified environment:

- Node.js 24.20.0.
- npm 11.19.0.

PowerShell uses `npm.cmd` because of the current execution policy.

### Verification

Successfully verified:

- npm dependency installation.
- Vite development server startup.
- React page served successfully in Chrome.
- Production build.
- ESLint checks.

### Pending frontend work

The initial scaffold exists, but the following original M0 objectives have not yet been implemented or verified:

- React Router configuration.
- Tailwind CSS configuration.
- Central Axios API client.
- Reusable component structure.
- Basic customer layout.
- Basic admin layout.

These must be assessed during M0.8 and completed or explicitly carried forward.

## 7. M0.5 — PostgreSQL Configuration

**Status:** Completed

### PostgreSQL environment

PostgreSQL is installed locally on Windows.

Verified version:

`PostgreSQL 18.7`

Windows service:

`postgresql-x64-18`

Service status was verified as Running.

### Database and application role

Database:

` tiffinflow_db `

Application role:

` tiffinflow_user `

The database is owned by the application role.

The application role was successfully used to connect to the database.

Verified query:

```sql
SELECT current_user, current_database();
```

The result confirmed the expected application role and database.

### Backend database configuration

File:

`backend/src/main/resources/application.properties`

Important settings:

```properties
spring.application.name=tiffinflow-backend

spring.datasource.url=jdbc:postgresql://localhost:5432/tiffinflow_db
spring.datasource.username=tiffinflow_user
spring.datasource.password=${TIFFINFLOW_DB_PASSWORD}
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=validate

spring.flyway.enabled=true
server.port=8081
```

The database password is supplied through the `TIFFINFLOW_DB_PASSWORD` environment variable.

The password must never be committed to Git or shared in project documentation.

### Flyway migration

Migration file:

`backend/src/main/resources/db/migration/V1__create_foundation_tables.sql`

The first migration successfully created these application tables:

1. `customer`
2. `admin`
3. `business_settings`

Flyway also created its internal migration-history table:

`flyway_schema_history`

The three application tables were inspected in PostgreSQL.

Their columns, primary keys, defaults and constraints were verified.

### Database design status

The approved logical design contains 12 application tables.

Only the three foundation tables above have been implemented so far.

The remaining application tables will be created in future migrations.

## 8. M0.6 — Docker Preparation

**Status:** Readiness checked; implementation deferred

The user explicitly selected:

**Approach B — Defer Docker implementation until deployment preparation.**

Docker Desktop was installed and checked.

Verified components:

- Docker CLI 29.6.2.
- Docker Compose 5.3.1.
- Docker Engine 29.6.2.
- Linux containers through WSL2.

Docker engine information was successfully retrieved after starting Docker Desktop.

### Current development decision

PostgreSQL remains a local Windows service.

Dockerfiles and Docker Compose have not been implemented.

No database containers or Docker volumes were created as part of M0.

Docker implementation will be revisited before deployment.

## 9. M0.7 — Project Documentation

**Status:** In Progress

The following documentation files have been created and their opening content verified:

| File | Purpose | Status |
|---|---|---|
| `README.md` | Project overview and development instructions | Created and verified |
| `docs/PROJECT_STATE.md` | Current project status | Created and verified |
| `docs/ARCHITECTURE.md` | System architecture | Created and verified |
| `docs/BUSINESS_REQUIREMENTS.md` | Approved business requirements | Created and verified |
| `docs/DATABASE_DESIGN.md` | Database design baseline | Created and verified |
| `docs/DECISIONS.md` | Approved project decisions | Created and verified |
| `docs/milestones/M0_PROJECT_SETUP.md` | M0 development record | Being created |

Documentation must continue to be maintained as implementation progresses.

The files must be committed to GitHub to serve as the permanent project handoff reference.

## 10. Important Decisions During M0

The following decisions must be preserved.

1. Java 25 remains the backend Java version.
2. Spring Boot 4.2.0 remains the approved backend framework version.
3. PostgreSQL 18.7 remains the development database.
4. The architecture remains a Modular Monolith.
5. TypeScript is used for the frontend.
6. PostgreSQL runs locally during development.
7. Docker implementation is deferred until deployment preparation.
8. Customer-visible prices and bills are excluded from V1.
9. WhatsApp API and AI features are excluded from V1.
10. Historical order prices must be preserved.
11. Billing must never include an order more than once.
12. All important project decisions must be documented before changing them.

## 11. Known Issues and Pending Work

The following items remain to be addressed before M0 can be closed.

### Backend

- Implement or verify a dedicated health endpoint.
- Verify its HTTP response.
- Confirm the intended modular package structure.
- Recheck backend build and test results during final verification.

### Frontend

- Assess React Router configuration.
- Assess Tailwind CSS configuration.
- Assess Axios API client configuration.
- Assess customer and admin layout scaffolding.
- Recheck frontend build and lint results.

### Git

- Verify current Git status.
- Verify the GitHub remote and push state.
- Verify branch strategy, including whether a `develop` branch is needed.
- Record the exact latest commit hash after documentation is committed.

### Database

- Reconfirm PostgreSQL connectivity.
- Reconfirm the first Flyway migration.
- Verify the current migration-history record.

### Docker

- Record Docker readiness.
- Do not create Dockerfiles or Compose configuration unless the user changes the approved deferral decision.

### Documentation

- Finish this M0 record.
- Update `PROJECT_STATE.md`.
- Verify all required documentation files.
- Commit and push documentation.

## 12. M0.8 — Final Verification Checklist

M0 will be considered complete only after the applicable final checks have been performed and their results recorded.

- [ ] Git repository and GitHub remote verified.
- [ ] Current branch and latest commit hash recorded.
- [ ] Working tree status verified.
- [ ] Backend build verified.
- [ ] Backend tests verified.
- [ ] Backend application startup verified.
- [ ] Health endpoint responds successfully.
- [ ] Frontend production build verified.
- [ ] Frontend development server verified.
- [ ] Frontend lint verified.
- [ ] PostgreSQL connectivity verified.
- [ ] Flyway migration status verified.
- [ ] Docker readiness recorded; implementation remains deferred.
- [ ] All project documentation updated.
- [ ] Documentation committed and pushed.
- [ ] Final M0 handoff prepared.
- [ ] M1 handoff prompt prepared.

A deferred task must be recorded as deferred, not reported as completed.

## 13. M0 Completion Criteria

M0 is complete when:

1. The development foundation is established.
2. The backend and frontend can be built and started.
3. Database connectivity and the initial migration are verified.
4. Remaining M0 scope is either completed or explicitly documented as deferred with approval.
5. Project documentation is committed to GitHub.
6. A verified final handoff is prepared.

M1 must not begin until the user explicitly confirms that M0 is complete.

---

**Document Status:** M0 development record — In Progress
**Project:** TiffinFlow
**Last Updated:** 10 December 2026
