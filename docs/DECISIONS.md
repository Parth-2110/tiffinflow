# TiffinFlow — Architecture and Project Decisions

## 1. Purpose

This document records the important technical, architectural and project decisions approved for TiffinFlow.

It acts as a reference during future development milestones.

A decision should not be changed silently. If a change becomes necessary, its reason and impact must be documented.

## 2. Technology Stack Decisions

The following technology choices are approved.

| Area | Approved Technology |
|---|---|
| Backend language | Java 25 |
| Backend framework | Spring Boot 4.2.0 |
| Backend build tool | Maven |
| Backend API | Spring Web REST |
| ORM / persistence | Spring Data JPA and Hibernate |
| Database | PostgreSQL 18.7 |
| Database migrations | Flyway |
| Authentication and security | Spring Security with JWT |
| Validation | Jakarta Bean Validation |
| API documentation | springdoc-openapi |
| Frontend library | React |
| Frontend language | TypeScript |
| Frontend build tool | Vite |
| Frontend routing | React Router |
| Frontend styling | Tailwind CSS |
| Frontend HTTP client | Axios |
| Backend testing | JUnit 5 and Mockito |
| Integration testing | Spring Boot integration tests and Testcontainers |
| Version control | Git and GitHub |
| Containerization | Docker and Docker Compose |

### Additional technical conventions

- Use Java `BigDecimal` for monetary calculations.
- Use PostgreSQL `NUMERIC` for monetary values.
- Use DTOs for API request and response data.
- Do not expose JPA entities directly through REST APIs.
- Use Flyway for database schema changes.
- Keep TypeScript strict mode enabled.
- Use UTF-8 encoding.
- Use INR as the currency.
- Use Asia/Kolkata as the business timezone.

## 3. Architecture Decisions

### 3.1 Modular Monolith

TiffinFlow will use a **Modular Monolith** architecture.

The backend will be deployed as one Spring Boot application, internally organized into independent business modules.

Microservices will not be used for V1.

### 3.2 Backend Package Structure

Base Java package:

`com.tiffinflow`

Approved modules:

- `common`
- `customer`
- `catalog`
- `menu`
- `order`
- `billing`
- `payment`
- `admin`

Business logic should remain within the appropriate module.

Shared functionality should be placed in `common` only when it is genuinely shared.

### 3.3 Frontend Architecture

The frontend will use:

- React with TypeScript.
- React Router for navigation.
- Tailwind CSS for styling.
- Axios for HTTP communication.
- A central API client for backend requests.

The application will provide separate customer and admin experiences.

### 3.4 API Convention

Base REST API prefix:

`/api/v1`

API request and response contracts will use DTOs.

## 4. Project Naming Decisions

| Item | Approved Name |
|---|---|
| GitHub repository | `tiffinflow` |
| Local project root | `TiffinFlow` |
| Maven group ID | `com.tiffinflow` |
| Backend artifact ID | `tiffinflow-backend` |
| Java base package | `com.tiffinflow` |
| Frontend directory | `frontend` |
| Frontend npm package | `tiffinflow-frontend` |

## 5. Database Decisions

1. PostgreSQL 18.7 is the approved database.
2. The database name is `tiffinflow_db`.
3. The application database role is `tiffinflow_user`.
4. Flyway manages database migrations.
5. Hibernate uses `ddl-auto=validate`.
6. Money uses PostgreSQL `NUMERIC` and Java `BigDecimal`.
7. Historical order-item prices and names are preserved through snapshots.
8. Customer mobile numbers are unique.
9. Customer flat numbers are not unique.
10. A customer can have only one order for a particular menu.
11. An order with `bill_id IS NULL` is unbilled.
12. Billing periods must be unique for each customer.
13. Payments belong to customers and may optionally be associated with bills.
14. The approved application database design contains 12 tables.

### Catalog design decision

`TiffinOption` and `AdditionalItem` will not be separate database tables.

Both are represented through `catalog_item`, using the item kind:

- `MAIN`
- `EXTRA`

A separate `menu_item` table is not part of the currently approved table list. The method of representing the selected catalog items for an individual menu remains an open design decision.

## 6. Business Decisions

### 6.1 Business Scope

TiffinFlow is designed for a home-based tiffin service serving approximately 30–40 customers.

The application replaces manual WhatsApp-based order collection and monthly billing workflows.

### 6.2 Customer Registration and Accounts

- Customers register using their mobile number and a four-digit PIN.
- Customer accounts are automatically approved after registration.
- The owner can deactivate customer accounts.
- The owner can reset a customer's PIN.
- Customer PINs must be securely hashed.
- Customer consent must be recorded.
- Multiple customers may share the same flat number.

### 6.3 Menu and Ordering

- Meal slots are BREAKFAST, LUNCH and DINNER.
- The owner manages daily menus.
- There is one menu per date and meal slot.
- The owner can stop accepting orders for a menu.
- There is no fixed ordering cutoff time.
- A customer can have one order per menu.
- Customers can edit or cancel their orders until the order is delivered or ordering is stopped.
- Comments and instructions must be stored exactly as submitted.
- The customer's flat number is copied onto the order when it is placed, preserving the delivery-address information associated with that order.

### 6.4 Delivery

Supported delivery statuses:

- `NOT_DELIVERED`
- `DELIVERED`

New orders default to `NOT_DELIVERED`.

### 6.5 Billing and Payments

- The owner generates monthly bills.
- The owner can generate statements for arbitrary date ranges.
- Orders must never be billed more than once.
- Partial payments are supported.
- Advance payments are supported.
- Unallocated credits carry forward to future bills.
- Manual payment methods are CASH, UPI and OTHER.
- The owner must see payment and adjustment history.
- Payment, advance-credit and outstanding-balance information is restricted to the admin experience. Customers must not see bills, prices, payment history, credits or outstanding balances.

### 6.6 Reports

The application will support:

- Customer statements.
- Daily kitchen summaries.
- PDF reports.
- Excel reports.
- Filtering by date and meal slot.

Kitchen summaries must calculate quantities from order-item records.

### 6.7 Privacy and Customer Experience

- Customer data must be isolated between customer accounts.
- Customers must not see other customers' information.
- Customer-facing prices and bills are excluded from V1.
- Customer financial information must remain admin-only.
- Authorization and data isolation must be enforced on the server, not only through frontend visibility.
- English is the only V1 interface language.
- INR is the currency.
- Asia/Kolkata is the timezone.

## 7. WhatsApp and AI Decisions

WhatsApp integration and AI features are deferred.

For V1:

- The owner shares the ordering link through the existing WhatsApp group.
- The application does not integrate with the WhatsApp API.
- No automated WhatsApp notifications are included.
- No AI processing is included in the critical order or billing workflow.
- Customer comments are stored as submitted.
- AI must never independently change order quantities, item prices or billing amounts.

The `order_instruction` table remains part of the approved database design for possible future use.

## 8. Docker and Development Environment Decisions

### 8.1 Current Development Setup

PostgreSQL runs locally as a Windows service.

The backend and frontend are developed locally.

### 8.2 Docker Strategy

The user has selected **Approach B: defer Docker implementation until deployment preparation**.

For the current milestone:

- Docker Desktop readiness has been checked.
- Dockerfiles are not being created yet.
- Docker Compose is not being implemented yet.
- PostgreSQL remains local on Windows.

Docker implementation will be revisited before deployment.

## 9. Security Decisions

The following security requirements are approved:

- Customer PINs must be hashed using BCrypt.
- Admin passwords must be stored as secure hashes.
- JWT-based authentication will be implemented.
- Customer and admin authorization must be enforced.
- Customer data isolation must be maintained.
- Customer financial information must be accessible only to authorized admin users.
- Request validation is required.
- Global exception handling is required.
- Database operations must use parameterized queries through the persistence layer.
- Money and order operations must use appropriate transaction boundaries.
- Sensitive credentials must never be committed to Git.
- Important operations must be auditable.

## 10. Testing Decisions

The approved testing tools are:

- JUnit 5.
- Mockito.
- Spring Boot integration testing.
- Testcontainers.

Testing will cover business rules, validation, security, ordering, billing, payments and database behavior.

## 11. V1 Exclusions

The following features are not included in V1:

- Online payment gateway.
- WhatsApp API integration.
- AI-assisted order processing.
- Hindi or Marathi interface.
- Customer-visible bills and prices.
- Subscription management.
- Advanced analytics.

These may be considered in later versions.

## 12. Deployment and Cost Decisions

- The project should aim for zero hosting cost where practical.
- Free hosting plans must be checked for their current limits and terms before selection.
- A custom domain is not required initially.
- Database backups are mandatory.
- Production deployment architecture will be decided in a later milestone.

## 13. Open Decisions

The following items remain open and must be resolved before the relevant implementation:

1. How individual daily menus will represent their selected catalog items without an approved `menu_item` table.
2. The detailed database model for advance-credit allocations.
3. How payment and credit allocation history will be represented and retained.
4. The exact audit-log event structure.
5. The final production hosting provider and deployment configuration.
6. The backup schedule and backup storage location.
7. Who will bear ongoing hosting costs, if any.
8. The scope, generation and retention rules for order idempotency keys.
9. Foreign-key deletion and update policies for the application tables.
10. The remaining detailed schema decisions, including columns and indexes, before their respective migrations are implemented.

## 14. Change Management

When an approved decision changes:

1. Explain why the existing decision is insufficient.
2. Describe the alternatives.
3. Explain the impact on the backend, frontend, database and deployment where applicable.
4. Obtain approval before changing the design.
5. Update this document and the related architecture or requirements documentation.

---

**Document Status:** Approved project decision baseline
**Project:** TiffinFlow
**Last Updated:** 10 December 2026