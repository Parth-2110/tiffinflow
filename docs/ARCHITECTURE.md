# TiffinFlow — System Architecture

**Project:** TiffinFlow – Tiffin Service Management System
**Architecture Style:** Modular Monolith
**Last Updated:** 10 December 2026

---

## 1. Architecture Overview

TiffinFlow is designed as a **Modular Monolith** web application.

The system consists of three primary parts:

1. **Frontend:** React and TypeScript web application.
2. **Backend:** Java 25 and Spring Boot REST API.
3. **Database:** PostgreSQL relational database.

The frontend and backend are separate applications. The backend communicates with PostgreSQL and exposes REST APIs to the frontend.

The application will initially be developed and operated locally. Docker implementation is deferred until deployment preparation.

## 2. High-Level Architecture

```text
                 CUSTOMER / ADMIN
                        |
                        v
                  Web Browser
                        |
                        v
           React + TypeScript Frontend
                        |
                        v
                Axios API Client
                        |
                        v
                  HTTP / REST
                  /api/v1/*
                        |
                        v
              Spring Boot Backend
                   Java 25
                        |
           +-------------+-------------+
           |             |             |
           v             v             v
       Customer       Menu &         Billing &
        Module        Order          Payment
                      Modules        Modules
           |             |             |
           +-------------+-------------+
                        |
                        v
                Spring Data JPA
                        |
                        v
                  PostgreSQL 18.7
```

This diagram represents the intended application architecture. Not all modules and API endpoints have been implemented yet.

## 3. Frontend Architecture

### Technology

- React
- TypeScript
- Vite
- React Router
- Tailwind CSS
- Axios

### Responsibilities

The frontend will provide two main interfaces:

**Customer Interface**

- Customer registration and login.
- View available menus.
- Place and manage orders.
- View own order history and delivery status.
- Customers cannot view item prices, order prices, bills or payment information in V1.

**Admin / Owner Dashboard**

- Manage customers.
- Manage menu items and daily menus.
- View and manage customer orders.
- Update delivery status.
- Generate bills and customer statements.
- Record manual payments.
- View kitchen reports.

### Frontend Structure

The frontend will be organized into feature-based areas as development progresses.

The following responsibilities are planned:

- Pages and reusable components.
- Feature-specific UI components.
- API communication through a central Axios client.
- Route management through React Router.
- Form validation and user input handling.
- Customer and admin interface separation.

**Current implementation status:**

- React + Vite + TypeScript project initialized.
- React Router configured.
- Initial routes and placeholder pages created for login, customer dashboard, admin dashboard and not-found pages.
- Tailwind CSS installed and configured.
- Central Axios API client created at `frontend/src/lib/api.ts`.
- Frontend environment variable typing configured in `frontend/src/vite-env.d.ts`.

The frontend must never connect directly to the PostgreSQL database. All application data must be accessed through backend APIs.

## 4. Backend Architecture

### Technology

- Java 25
- Spring Boot 4.2.0
- Maven
- Spring Web MVC
- Spring Data JPA
- Hibernate
- Spring Security
- Bean Validation
- Flyway
- PostgreSQL Driver
- springdoc-openapi

### Architecture Style: Modular Monolith

The backend will run as one Spring Boot application.

Instead of creating separate microservices, business functionality will be organized into independent logical modules within the same application.

### Planned Package Structure

Base package:

`com.tiffinflow`

Planned modules:

```text
com.tiffinflow
|
+-- common
|
+-- customer
|
+-- catalog
|
+-- menu
|
+-- order
|
+-- billing
|
+-- payment
|
+-- admin
```

### Module Responsibilities

| Module | Responsibility |
|---|---|
| common | Shared utilities, exceptions, common configuration and reusable components |
| customer | Customer registration, profiles and account management |
| catalog | Main items, extra items and meal-slot configuration |
| menu | Daily menu management |
| order | Customer orders, order items and delivery status |
| billing | Monthly bills and customer statements |
| payment | Manual payment recording and payment history |
| admin | Admin authentication and owner operations |

These are the planned logical modules. Their implementation will happen in subsequent milestones.

**Current implementation status:**

The `common` package currently contains:

- Basic health endpoint.
- Initial Spring Security configuration.

The health endpoint is available at:

`GET /api/v1/health`

It has been verified to return HTTP 200 with the application name and status `UP`.

The remaining business modules and their APIs are planned for subsequent development.

### Internal Backend Flow

Each feature module will generally follow this structure:

```text
Controller
    |
    v
Service
    |
    v
Repository
    |
    v
Database
```

**Controller**

- Receives HTTP requests.
- Validates incoming request data.
- Returns appropriate API responses.

**Service**

- Contains business logic.
- Enforces business rules.
- Coordinates database operations.

**Repository**

- Handles database access through Spring Data JPA.

**DTO (Data Transfer Object)**

- Defines the data exchanged between frontend and backend.
- Prevents exposing database entities directly through APIs.

Business logic should remain inside its relevant module. Shared functionality should be placed in the common module only when genuinely reusable.

## 5. Database Architecture

### Technology

- PostgreSQL 18.7
- Spring Data JPA
- Hibernate
- Flyway Database Migration

### Database Configuration

| Setting | Value |
|---|---|
| Database | `tiffinflow_db` |
| Database User | `tiffinflow_user` |
| Host | `localhost` |
| Port | `5432` |
| Character Encoding | UTF8 |
| Currency | INR |
| Timezone | Asia/Kolkata |

Database credentials are supplied through environment variables and must not be committed to Git.

### Database Schema Management

Flyway is responsible for managing database schema changes.

Migration files are stored at:

`backend/src/main/resources/db/migration/`

Migration naming convention:

`V1__create_foundation_tables.sql`

Each new database change will be introduced through an appropriately numbered migration.

Hibernate is configured with:

`spring.jpa.hibernate.ddl-auto=validate`

This means Hibernate validates the database schema against the application's entity mappings instead of automatically creating or modifying tables.

### Current Database Status

The first migration has been executed successfully.

The following application tables currently exist:

1. `customer`
2. `admin`
3. `business_settings`

Flyway also maintains its own migration history table:

`flyway_schema_history`

Other business tables will be introduced through subsequent migrations.

### Database Design Principles

- Use `BIGINT` identity primary keys where appropriate.
- Use foreign keys to maintain relationships.
- Use database constraints to protect important data rules.
- Use `NUMERIC` for monetary values.
- Use Java `BigDecimal` for monetary calculations.
- Store historical item names and prices in order-item snapshots.
- Store the customer's flat number as an order-time snapshot.
- Keep historical billing and payment records consistent.
- Use database transactions for operations that must succeed or fail together.

## 6. API Communication

The frontend will communicate with the backend using HTTP REST APIs.

API base path:

`/api/v1`

Examples of planned endpoints:

| Feature | Example API |
|---|---|
| Customer registration | `POST /api/v1/customers/register` |
| Customer login | `POST /api/v1/auth/customer/login` |
| View menus | `GET /api/v1/menus` |
| Place order | `POST /api/v1/orders` |
| View customer orders | `GET /api/v1/orders/my` |
| Record payment | `POST /api/v1/payments` |

These are illustrative endpoint conventions. They are not implemented or finalized API contracts.

The frontend uses a centralized Axios API client at `frontend/src/lib/api.ts` to prepare communication with backend endpoints.

The backend will return structured JSON responses and appropriate HTTP status codes.

## 7. Authentication and Security Architecture

Security is a core requirement of TiffinFlow.

### Planned Authentication

**Customer**

- Mobile number and four-digit PIN.
- PIN stored as a BCrypt hash.
- JWT-based authentication.
- Login rate limiting and temporary lockout protections.

**Admin**

- Username and password.
- Password stored as a secure hash.
- JWT-based authentication.

### Authorization

Two primary roles are planned:

- `CUSTOMER`
- `ADMIN`

Customers must only access their own permitted personal information and order records.

Billing, payment information and financial reports are restricted to the admin / owner. Customers must never receive access to another customer's information.

Admins will have access to owner-management functionality.

### Current Security Implementation

The backend currently has an initial Spring Security configuration:

- `GET /api/v1/health` is publicly accessible.
- Other requests require authentication under the current basic configuration.

JWT authentication, customer/admin login, role-based authorization and customer data isolation are not yet implemented.

The current backend is not yet a production-secured application.

### Additional Security Principles

- Validate all incoming data.
- Never expose password or PIN hashes through APIs.
- Use DTOs instead of exposing database entities.
- Use parameterized database operations through JPA.
- Implement centralized exception handling.
- Keep secrets outside source control.
- Maintain audit records for important administrative operations.

## 8. Order, Billing and Payment Architecture

### Order Management

- A customer can place an order for an available menu.
- One order is allowed per customer per menu.
- Customers can update quantities rather than creating duplicate orders.
- Order items preserve item name and unit-price snapshots.
- The customer's flat number is copied onto the order when it is placed. Later changes to the customer's flat number must not change historical order records.
- Customer comments are stored exactly as entered.
- Delivery status is tracked separately.
- The default delivery status is `NOT_DELIVERED`.
- The owner can stop accepting orders for a menu.
- Customers can edit or cancel eligible orders until the order is delivered or ordering has been stopped.

### Billing

- Bills are generated for customer orders over a selected period.
- Previously billed orders must never be billed again.
- Historical order prices must remain unchanged.
- Customer statements can cover monthly or arbitrary date ranges.
- Billing and statement functionality is restricted to the owner/admin.

### Payments

- Payments are recorded manually.
- Supported payment methods: CASH, UPI and OTHER.
- Partial and advance payments are supported.
- Payments must retain their history.
- Unallocated advance payments can be carried forward as customer credit.
- Available customer credits can be adjusted against future bills.

Financial calculations must distinguish between:

- **Bill balance:** Billed amount minus payments allocated to that bill.
- **Customer credit:** Unallocated advance payments available for future bills.
- **Net amount due:** Outstanding bill balance after applicable customer credits are adjusted.

The exact database allocation model for advance payments and credits will be finalized during database design.

These operations will use appropriate transaction boundaries and database constraints to protect financial consistency.

## 9. Reports and Exports

The planned reporting functionality includes:

**Daily Kitchen Report**

- Filter by date.
- Filter by meal slot.
- Aggregate quantities from order items.
- Support printing and export.

**Customer Statement**

- Show billed orders.
- Show payments received.
- Show outstanding balance.
- Account for applicable customer credits.
- Support selected date ranges.

Planned export formats:

- PDF
- Excel

The libraries for these exports will be selected and integrated during the relevant development milestone.

Customer statements and financial reports are owner/admin functionality. They are not customer-facing in V1.

## 10. Runtime and Development Environment

### Current Development Setup

| Component | Current Setup |
|---|---|
| Operating System | Windows 11 |
| IDE | IntelliJ IDEA |
| Java | Java 25.0.2 |
| Maven | 3.9.16 |
| Node.js | 24.20.0 |
| npm | 11.19.0 |
| PostgreSQL | 18.7 |
| Backend Port | 8081 |
| Frontend | Vite development server |
| Version Control | Git and GitHub |

PostgreSQL currently runs as a local Windows service.

The backend connects to the local PostgreSQL database.

The frontend runs separately using the Vite development server.

### Docker Strategy

Docker Desktop and Docker Compose are installed and their readiness has been checked.

However, Dockerfiles, Compose configuration and container-based execution are intentionally deferred until deployment preparation.

During current development:

- PostgreSQL runs locally on Windows.
- The backend runs locally.
- The frontend runs locally.
- Docker is not required for normal development.

The deployment architecture will be finalized when deployment preparation begins.

## 11. Testing Architecture

The project will use the following testing technologies:

- JUnit 5
- Mockito
- Spring Boot Test support
- Testcontainers

Planned testing levels:

**Unit Tests**

- Test individual service methods.
- Verify business rules.
- Test calculations and validation logic.

**Integration Tests**

- Verify interaction between application components.
- Verify database operations.
- Test API behavior.

**Database Tests**

- Verify Flyway migrations.
- Verify PostgreSQL-specific constraints and behavior.

The basic Spring Boot test currently passes using an H2 in-memory test database.

PostgreSQL connectivity and Flyway V1 execution have also been verified separately. PostgreSQL-specific integration testing with Testcontainers will be added as the project develops.

## 12. Operational Principles

The following principles will guide implementation:

1. Keep the architecture simple and maintainable.
2. Prefer a Modular Monolith over unnecessary microservices.
3. Keep business logic within the appropriate backend module.
4. Preserve historical billing and order data.
5. Protect customer data through authorization and validation.
6. Use transactions for critical order and financial operations.
7. Prevent duplicate billing and unsafe repeated requests.
8. Maintain audit logs for important operations.
9. Keep credentials and secrets out of Git.
10. Maintain reliable database backups.
11. Avoid introducing unnecessary paid infrastructure.
12. Keep AI and WhatsApp integrations outside critical order and billing workflows in V1.

## 13. Future Enhancements

The architecture should allow future enhancements without complicating the initial version.

Potential future capabilities:

- WhatsApp integration.
- AI-assisted interpretation of customer comments.
- Additional reporting.
- Improved deployment automation.

These capabilities are outside the initial V1 implementation scope.

AI must never independently change order quantities, prices or billing calculations.

---

**Document Status:** Updated architecture documentation
**Project:** TiffinFlow
**Architecture Style:** Modular Monolith
**Last Updated:** 10 December 2026