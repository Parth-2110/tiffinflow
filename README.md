# TiffinFlow

**Tiffin Service Management System**

TiffinFlow is a mobile-first web application designed to simplify the daily operations of a home-based tiffin service.

It replaces manual WhatsApp-based order collection and monthly billing workflows with a centralized system for menu management, customer orders, delivery tracking, billing and payment management.

## Project Overview

TiffinFlow is being developed for a tiffin business serving approximately 30–40 customers.

The application will provide two interfaces:

- **Customer:** Register, browse daily menus, place orders and manage their own orders.
- **Admin:** Manage customers, catalog items, menus, orders, deliveries, billing, payments and reports.

The owner can continue sharing the application ordering link through the existing WhatsApp group. WhatsApp API integration is not included in V1.

## Main Features

- Customer registration and account management.
- Centralized catalog of main items and extras.
- Daily menus for breakfast, lunch and dinner.
- Customer order placement, editing and cancellation.
- Delivery status tracking.
- Monthly billing and arbitrary-date customer statements.
- Manual payments, partial payments and advance credits.
- Daily kitchen summaries.
- PDF and Excel reports.
- Administrative audit history.

## Technology Stack

| Component | Technology |
|---|---|
| Backend | Java 25, Spring Boot 4.2.0 |
| Build Tool | Maven |
| API | Spring Web REST |
| Persistence | Spring Data JPA, Hibernate |
| Security | Spring Security, JWT |
| Validation | Jakarta Bean Validation |
| Database | PostgreSQL 18.7 |
| Migrations | Flyway |
| API Documentation | springdoc-openapi |
| Frontend | React, TypeScript |
| Frontend Build Tool | Vite |
| Routing | React Router |
| Styling | Tailwind CSS |
| HTTP Client | Axios |
| Testing | JUnit 5, Mockito, Testcontainers |
| Version Control | Git, GitHub |
| Containerization | Docker, Docker Compose |

## Architecture

TiffinFlow uses a **Modular Monolith** architecture.

The backend is organized into business modules within one Spring Boot application. Microservices are not part of V1.

REST API prefix:

`/api/v1`

## Project Structure

```text
TiffinFlow/
├── backend/                 # Spring Boot backend
├── frontend/                # React + TypeScript frontend
├── docker/                  # Future Docker configuration
├── docs/
│   ├── milestones/          # Milestone-wise development records
│   ├── PROJECT_STATE.md     # Current project progress
│   ├── ARCHITECTURE.md      # System architecture
│   ├── BUSINESS_REQUIREMENTS.md
│   ├── DATABASE_DESIGN.md
│   └── DECISIONS.md         # Approved project decisions
├── .gitignore
├── README.md
└── LICENSE
```

## Development Environment

The current development environment uses:

- Java 25.0.2
- Maven 3.9.16
- Node.js 24.20.0
- npm 11.19.0
- PostgreSQL 18.7
- Docker Desktop (readiness verified)
- IntelliJ IDEA
- Windows 11

PostgreSQL currently runs locally as a Windows service.

Docker implementation has deliberately been deferred until deployment preparation.

## Running the Application

### Backend

Open a terminal in the `backend/` directory.

Run:

```powershell
mvn spring-boot:run
```

The backend uses port `8081`.

Database connection configuration is stored in:

`backend/src/main/resources/application.properties`

Set the `TIFFINFLOW_DB_PASSWORD` environment variable before starting the backend.

### Frontend

Open another terminal in the `frontend/` directory.

Install dependencies:

```powershell
npm.cmd install
```

Start the development server:

```powershell
npm.cmd run dev
```

Create a production build:

```powershell
npm.cmd run build
```

Run frontend lint checks:

```powershell
npm.cmd run lint
```

## Database Migrations

Flyway manages database schema changes.

Migration directory:

`backend/src/main/resources/db/migration/`

The first migration creates the foundation tables:

`V1__create_foundation_tables.sql`

Hibernate is configured to validate the database schema rather than automatically modify it.

## Project Documentation

| Document | Description |
|---|---|
| [Project State](docs/PROJECT_STATE.md) | Current development status and completed work |
| [Architecture](docs/ARCHITECTURE.md) | Technical architecture and application structure |
| [Business Requirements](docs/BUSINESS_REQUIREMENTS.md) | Approved business requirements |
| [Database Design](docs/DATABASE_DESIGN.md) | Database tables, relationships and constraints |
| [Project Decisions](docs/DECISIONS.md) | Approved technical and architectural decisions |
| [Milestone Records](docs/milestones/) | Development history by milestone |

## Development Roadmap

| Milestone | Scope | Status |
|---|---|---|
| M0 | Project Setup and Initialization | In Progress |
| M1 | Database and Backend Foundation | Planned |
| M2 | Customer Management and Authentication | Planned |
| M3 | Catalog and Menu Management | Planned |
| M4 | Customer Ordering | Planned |
| M5 | Delivery Management | Planned |
| M6 | Billing and Payments | Planned |
| M7 | Reports and Administration | Planned |
| M8 | Frontend Integration and Refinement | Planned |
| M9 | Testing and Deployment Preparation | Planned |

Milestone scope and sequencing will be maintained in the project documentation.

## V1 Scope Exclusions

The following are deliberately excluded from V1:

- Online payment gateway.
- WhatsApp API integration.
- AI-assisted order processing.
- Hindi and Marathi interface.
- Customer-visible prices and bills.
- Subscription management.
- Advanced analytics.

## Important Development Principles

- Preserve historical order and financial data.
- Prevent duplicate orders and billing.
- Keep customer data isolated.
- Store passwords and PINs securely as hashes.
- Use transactions for critical order and financial operations.
- Keep secrets and credentials out of version control.
- Document important architectural and database changes.
- Maintain regular database backups.

## Repository

GitHub: [https://github.com/Parth-2110/tiffinflow](https://github.com/Parth-2110/tiffinflow)

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE).