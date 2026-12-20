# TiffinFlow — Milestone 0: Project Setup and Initialization

## 1. Milestone Overview

**Milestone:** M0 — Project Setup and Initialization
**Project:** TiffinFlow
**Status:** M0 technical work completed; final handoff and acceptance pending
**Technology baseline:** Java 25, Spring Boot 4.2.0, PostgreSQL 18.7, React and TypeScript

### Objective

Establish the development foundation for TiffinFlow before beginning business-feature implementation.

M0 covers project initialization, version control, backend and frontend scaffolding, PostgreSQL connectivity, Docker readiness and project documentation.

M0 is not complete until the remaining finalization tasks have been performed and documented.

## 2. M0 Task Summary

| Task | Description | Status |
|---|---|---|
| M0.1 | Project initialization and technology decisions | Completed |
| M0.2 | Git and GitHub setup | Completed |
| M0.3 | Backend initialization | Completed; business modules deferred |
| M0.4 | Frontend initialization | Completed; feature layouts remain basic placeholders |
| M0.5 | PostgreSQL configuration and initial migration | Completed |
| M0.6 | Docker preparation | Readiness checked; implementation deferred by decision |
| M0.7 | Project documentation | Reviewed and updated; final closure record being completed |
| M0.8 | Final verification | Technical checks and Git verification completed; handoff and acceptance pending |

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
| `61f5499` | `docs: add project documentation and M0 setup record` |

The commits above are recorded historical commits.

The exact commit hash for the initial Flyway migration was not recorded in this handoff.
### Branch strategy
Approved and verified strategy:

- `main`: stable, verified code.
- `develop`: integration branch for ongoing development.
- `feature/...`: feature branches created from `develop`.

Both `main` and `develop` have been created and pushed to GitHub.

At the branch verification checkpoint on 11 December 2026, both branches pointed to `fbd950a` (`docs: finalize M0 project documentation`).

The current working branch is `develop`, tracking `origin/develop`. The working tree was clean and both remote branches were synchronized.

The final M0 closure documentation is being recorded on `develop`.

## 5. M0.3 — Backend Initialization

**Status:** Completed — foundation established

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

### Backend health endpoint

Implemented:

`backend/src/main/java/com/tiffinflow/common/health/HealthController.java`

Endpoint:

`GET /api/v1/health`

Verified response:

- HTTP status: `200 OK`
- Application: `tiffinflow-backend`
- Status: `UP`

### Security configuration

Implemented:

`backend/src/main/java/com/tiffinflow/common/config/SecurityConfig.java`

Current foundation behavior:

- `/api/v1/health` is publicly accessible.
- Other requests require authentication.

JWT authentication and complete customer/admin authorization have not yet been implemented.

### Build and test verification

Verified:

- Maven validation succeeded.
- Backend compilation succeeded.
- Backend test execution succeeded.
- One basic test passed with no failures or errors.
- `mvn -B -ntp clean compile` succeeded.
- `mvn -B -ntp test` succeeded.
- Backend application started successfully from IntelliJ.
- Health endpoint returned HTTP 200.

The basic automated test uses an H2 in-memory database, not PostgreSQL.

PostgreSQL connectivity and Flyway were separately verified during application startup.

### Backend package structure

The approved business modules are:

- `common`
- `customer`
- `catalog`
- `menu`
- `order`
- `billing`
- `payment`
- `admin`

The initial `common` packages contain the health controller and security configuration.

The complete business-module package structure and feature implementation will be established in subsequent milestones.

## 6. M0.4 — Frontend Initialization

**Status:** Completed — initial application scaffold established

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

### Implemented frontend foundation

The following have been configured:

- React Router navigation.
- Basic routes for login, customer dashboard and admin dashboard.
- Not-found route.
- Tailwind CSS v4.
- Axios dependency.
- Central Axios API client.
- Vite environment variable typing.
- Basic placeholder page components.

Important files:

- `frontend/src/App.tsx`
- `frontend/src/main.tsx`
- `frontend/src/lib/api.ts`
- `frontend/src/vite-env.d.ts`
- `frontend/src/index.css`
- `frontend/vite.config.ts`

### Verification

Successfully verified:

- npm dependency installation.
- Vite development server startup.
- React application served successfully in Chrome.
- Login route.
- Customer dashboard route.
- Admin dashboard route.
- Invalid route and not-found page.
- Production build.
- ESLint checks.
- npm audit reported zero vulnerabilities.

The frontend currently contains initial scaffolding and placeholder pages. Full customer and admin layouts, business functionality and backend integration remain future work.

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

`tiffinflow_db`

Application role:

`tiffinflow_user`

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

### Database migration verification

Verified:

- PostgreSQL service running.
- Application role successfully connected to `tiffinflow_db`.
- Flyway migration version 1 recorded.
- Migration description: `create foundation tables`.
- Migration success: `true`.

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

**Status:** Completed — documentation reviewed, updated, committed and pushed.

| File | Purpose | Status |
|---|---|---|
| `README.md` | Project overview and development instructions | Updated, committed and pushed |
| `docs/PROJECT_STATE.md` | Current project status | Updated, committed and pushed |
| `docs/ARCHITECTURE.md` | System architecture | Updated, committed and pushed |
| `docs/BUSINESS_REQUIREMENTS.md` | Approved business requirements | Updated, committed and pushed |
| `docs/DATABASE_DESIGN.md` | Database design baseline | Updated, committed and pushed |
| `docs/DECISIONS.md` | Approved project decisions | Updated, committed and pushed |
| `docs/milestones/M0_PROJECT_SETUP.md` | M0 development record | Updated, committed and pushed |

The documentation is maintained as the shared project reference across milestone conversations.

Future implementation milestones must update the relevant project documentation whenever meaningful decisions or implementation changes occur.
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
9. Customer financial information is restricted to authorized administrators.
10. WhatsApp API and AI features are excluded from V1.
11. Historical order prices must be preserved.
12. Billing must never include an order more than once.
13. All important project decisions must be documented before changing them.

## 11. Known Issues and Deferred Work

### Backend

- The initial backend foundation is established.
- Complete business-module packages and business functionality are deferred to subsequent milestones.
- JWT authentication and complete authorization are not implemented yet.
- No business APIs have been implemented yet.

### Frontend

- Initial routing, styling and API client are configured.
- Customer and admin pages remain placeholders.
- Business workflows and backend integration are deferred to subsequent milestones.

### Git

- Application foundation changes are committed and pushed.
- Documentation updates are committed and pushed.
- `main` and `develop` are created and pushed.
- Branch tracking and clean working-tree status were verified.
- Final M0 closure documentation is being recorded on `develop`.

### Database

- PostgreSQL connectivity and the first Flyway migration are verified.
- Remaining application tables are planned for subsequent migrations.

### Docker

- Docker readiness is verified.
- Implementation remains deferred by user decision.
- Do not create Dockerfiles or Compose configuration unless the user changes the approved deferral decision.

### Documentation

- The seven project documentation files have been reviewed, updated, committed and pushed.
- Future documentation updates must reflect actual implementation status and preserve approved project decisions.

## 12. M0.8 — Final Verification Checklist

Technical verification completed:

- [x] Backend build verified.
- [x] Backend tests verified.
- [x] Backend application startup verified.
- [x] Health endpoint responds successfully.
- [x] Frontend production build verified.
- [x] Frontend development server verified.
- [x] Frontend routes verified.
- [x] Frontend lint verified.
- [x] Frontend dependency audit verified.
- [x] PostgreSQL connectivity verified.
- [x] Flyway migration status verified.
- [x] Docker readiness recorded; implementation remains deferred.

Final project closure tasks:

- [x] Git repository and GitHub remote verified.
- [x] Final working-tree status verified.
- [x] Application foundation commit recorded.
- [x] Documentation commit recorded.
- [x] `develop` branch created and pushed.
- [x] Branch tracking and remote synchronization verified.
- [x] Project documentation reviewed, committed and pushed.
- [ ] Final M0 handoff prepared.
- [ ] M1 handoff prompt prepared.
- [ ] Explicit user acceptance of M0 completion received.

A deferred task must be recorded as deferred, not reported as completed.

## 13. M0 Completion Criteria

M0 is complete when:

1. The development foundation is established.
2. The backend and frontend can be built and started.
3. Database connectivity and the initial migration are verified.
4. Remaining M0 scope is either completed or explicitly documented as deferred with approval.
5. Project documentation is committed to GitHub.
6. The approved Git branch structure is established.
7. A verified final handoff is prepared.

M1 must not begin until the user explicitly confirms that M0 is complete.

---

**Document Status:** M0 technical work completed — final acceptance pending
**Project:** TiffinFlow
**Last Updated:** 11 December 2026