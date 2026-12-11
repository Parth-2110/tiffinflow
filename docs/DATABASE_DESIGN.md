# TiffinFlow — Database Design

## 1. Purpose

This document describes the approved logical database design for TiffinFlow.

The database will use PostgreSQL 18.7 and will be managed through Flyway migrations.

The design must support:

- Customer management.
- Catalog and meal-slot configuration.
- Daily menu management.
- Order placement and delivery tracking.
- Historical order-price preservation.
- Monthly billing and customer statements.
- Manual payments and advance credits.
- Administrative operations and audit history.

The database must preserve historical and financial accuracy.

Customer financial information must be restricted to admin/owner access. Database relationships and backend authorization must not expose bills, payments, advance credits or outstanding balances to customers.

## 2. Database Configuration

| Setting | Value |
|---|---|
| Database | `tiffinflow_db` |
| Database user | `tiffinflow_user` |
| Database host | `localhost` |
| PostgreSQL port | `5432` |
| PostgreSQL version | 18.7 |
| Character encoding | UTF8 |
| Currency | INR |
| Timezone | Asia/Kolkata |

Database passwords must be supplied through environment variables and must never be committed to Git.

## 3. Database Design Principles

1. Use relational tables with primary and foreign keys.
2. Use appropriate unique constraints to prevent duplicate records.
3. Use database constraints to protect important business rules.
4. Use `BIGINT` identity columns for primary keys where appropriate.
5. Use `NUMERIC` for monetary values.
6. Use Java `BigDecimal` for monetary calculations.
7. Preserve historical item names and prices in order-item snapshots.
8. Use transactions for operations that modify related financial records.
9. Use Flyway for all schema changes.
10. Do not allow Hibernate to automatically modify the production schema.
11. Preserve historical order and delivery information independently of later customer-profile changes.
12. Restrict customer access to their own permitted operational information. Financial records are accessible only to admin users.

Hibernate configuration:

`spring.jpa.hibernate.ddl-auto=validate`

## 4. Approved Application Tables

The approved database design contains 12 application tables.

| No. | Table | Responsibility |
|---:|---|---|
| 1 | `customer` | Customer accounts and profile information |
| 2 | `catalog_item` | Centrally configured main and extra items |
| 3 | `item_meal_slot` | Meal slots associated with catalog items |
| 4 | `menu` | Daily menus for specific dates and meal slots |
| 5 | `orders` | Customer orders for menus |
| 6 | `order_item` | Items and quantities belonging to orders |
| 7 | `order_instruction` | Customer comments and instructions associated with orders |
| 8 | `bill` | Customer billing periods and bill records |
| 9 | `payment` | Manual payments and advance payment records |
| 10 | `admin` | Owner/admin accounts |
| 11 | `business_settings` | Single business configuration record |
| 12 | `audit_log` | Records of important system actions |

Flyway also creates its own internal table:

`flyway_schema_history`

This is a Flyway management table, not an application business table.

The approved application table list remains unchanged. Any proposed additional table must be discussed and approved before implementation.

## 5. Current Database Implementation Status

<badge color="success">V1 migration applied and verified</badge>

The first Flyway migration has been successfully applied and verified in the local PostgreSQL database.

### Existing application tables

The following three application tables have been created and verified:

- `customer`
- `admin`
- `business_settings`

The following Flyway table also exists:

- `flyway_schema_history`

### Planned application tables

The remaining nine application tables are part of the approved logical design but have not yet been created:

- `catalog_item`
- `item_meal_slot`
- `menu`
- `orders`
- `order_item`
- `order_instruction`
- `bill`
- `payment`
- `audit_log`

They will be introduced through subsequent Flyway migrations.

No future table should be treated as implemented until its migration has been created, applied and verified.

## 6. Table Design

The following sections describe the responsibility and important design requirements of each table.

Exact column definitions, data types, indexes and constraints for future tables will be finalized in their respective database implementation tasks.

### 6.1 customer

**Purpose:** Stores customer account and profile information.

Important fields in the existing migration:

| Column | Purpose |
|---|---|
| `id` | Primary key |
| `full_name` | Customer's full name |
| `mobile_number` | Unique customer mobile number |
| `pin_hash` | BCrypt-hashed customer PIN |
| `flat_number` | Customer's flat number |
| `is_active` | Account active/deactivated status |
| `consent_accepted_at` | Date and time of consent |
| `consent_notice_version` | Accepted privacy notice version |
| `created_at` | Record creation timestamp |
| `updated_at` | Last update timestamp |

Important constraints:

- Mobile number must be unique.
- Mobile number must follow the approved Indian 10-digit format.
- Full name cannot be blank.
- Flat number cannot be blank.
- PIN must be stored as a hash, never as plain text.

**Important business rules:**

- Flat number is not unique. Multiple customers may share the same flat number.
- Customers can update their profile information subject to application rules.
- Changing a customer's flat number must not change the flat number already recorded on historical orders.

### 6.2 catalog_item

**Purpose:** Stores centrally configured tiffin items and additional items.

The catalog uses two item kinds:

- `MAIN`
- `EXTRA`

Catalog items are reused when creating menus.

The owner manages catalog information and pricing.

Historical order records must not depend on the current catalog price. Order-item snapshots preserve the historical values.

### 6.3 item_meal_slot

**Purpose:** Associates catalog items with supported meal slots.

Supported meal slots:

- `BREAKFAST`
- `LUNCH`
- `DINNER`

This association controls which meal slots a catalog item is eligible for.

An item may be associated with one or more meal slots.

Slot eligibility does not automatically mean that the item is selected for every menu in that meal slot.

### 6.4 menu

**Purpose:** Represents a daily menu for a particular date and meal slot.

Important business rules:

- One menu per date and meal slot.
- A menu belongs to one supported meal slot.
- The owner controls menu availability.
- The owner can stop accepting orders for a menu.
- The owner controls which catalog items are available on each menu.

A unique constraint must prevent more than one menu from being created for the same date and meal slot.

**Design point to finalize:**

The approved table list does not include a separate `menu_item` mapping table.

We must explicitly decide how the database represents the catalog items selected for an individual daily menu.

The `item_meal_slot` association only identifies which meal slots a catalog item is eligible for. It does not necessarily represent the owner's selected subset for a particular date.

This must be resolved before implementing the menu schema, without silently adding an unapproved table or choosing an alternative storage model without discussion.

### 6.5 orders

**Purpose:** Stores customer orders placed against daily menus.

Important design requirements:

- Each order belongs to one customer.
- Each order belongs to one menu.
- A customer can have only one order for a particular menu.
- Order records must preserve the customer's flat number at the time of ordering.
- Delivery status defaults to `NOT_DELIVERED`.
- The order can be associated with a bill after billing.

Important constraints and invariants:

- Unique constraint on `(customer_id, menu_id)`.
- A unique idempotency key prevents repeated submission of the same operation.
- `bill_id IS NULL` identifies an order that has not yet been billed.
- Once associated with a bill, the order must not be billed again.

**Flat number snapshot:**

The customer's flat number at order placement must be copied onto the order.

Later changes to the customer's profile flat number must not modify the flat number recorded on existing orders.

**Delivery status:**

The approved delivery statuses are:

- `NOT_DELIVERED`
- `DELIVERED`

New orders default to `NOT_DELIVERED`.

**Order editing and cancellation:**

Customer editing and cancellation restrictions must be enforced by backend business logic.

A customer can edit or cancel an order only while the order has not been delivered and ordering has not been stopped for its menu.

### 6.6 order_item

**Purpose:** Stores individual catalog items and quantities belonging to an order.

Each order can contain multiple order-item records.

Important fields and values to preserve:

- Reference to the order.
- Reference to the catalog item where appropriate.
- Item name snapshot.
- Unit-price snapshot.
- Quantity.
- Line total.

The snapshot fields are essential.

For example, if the owner changes the current price of an item, an existing order must continue to use the price recorded when that order was placed.

The catalog-item reference is useful for identifying the original catalog item, but historical item name and price snapshots must remain authoritative for billing and historical reporting.

Monetary values must use PostgreSQL `NUMERIC` and Java `BigDecimal`.

### 6.7 order_instruction

**Purpose:** Stores customer comments and special instructions associated with orders.

Important business requirements:

- Comments must be stored exactly as submitted.
- The system must not silently rewrite or interpret the original comment.
- Instructions must remain associated with the relevant order.

This table is retained in the approved design for possible future AI-assisted functionality.

AI features are not part of V1 and must not modify critical order or billing operations.

### 6.8 bill

**Purpose:** Stores customer billing records for selected billing periods.

Important requirements:

- A bill belongs to a customer.
- A bill covers a defined start date and end date.
- Billing must include eligible unbilled orders.
- An order must never be billed twice.
- Repeating the same billing operation must not create duplicate charges.

Approved uniqueness rule:

`UNIQUE(customer_id, period_start, period_end)`

The database must also protect order-to-bill associations.

Historical bill amounts must remain consistent with the underlying historical order prices and billing records.

Billing records and statements are restricted to admin/owner access.

### 6.9 payment

**Purpose:** Stores manual payment records and advance payment information.

Supported methods:

- `CASH`
- `UPI`
- `OTHER`

Important requirements:

- A payment belongs to a customer.
- A payment may optionally be associated with a bill.
- Partial payments are supported.
- Advance payments are supported.
- Unallocated advance credits carry forward.
- Credits can be adjusted against future bills.
- Complete payment and adjustment history must be preserved.

A payment can exist without a bill association when it represents an unallocated advance.

The design must prevent the same payment or credit from being applied more than once.

**Payment allocation design requirement:**

The payment design must support recording a payment independently of bill allocation.

It must also preserve the history of how payment amounts and advance credits are allocated to bills, including partial allocations and future adjustments.

The exact allocation model remains an open design decision. It must be finalized before implementing the payment schema. No additional table or allocation structure is approved implicitly by this requirement.

Payment records, advance credits and allocation history are restricted to admin/owner access.

### 6.10 admin

**Purpose:** Stores owner/admin login accounts.

Important fields in the existing migration:

| Column | Purpose |
|---|---|
| `id` | Primary key |
| `username` | Unique admin username |
| `password_hash` | Secure password hash |
| `is_active` | Account active/deactivated status |
| `created_at` | Record creation timestamp |
| `updated_at` | Last update timestamp |

Important constraints:

- Username must be unique.
- Username cannot be blank.
- Passwords must never be stored in plain text.

Multiple admin accounts are supported.

### 6.11 business_settings

**Purpose:** Stores the business's core configuration.

Important fields in the existing migration:

| Column | Purpose |
|---|---|
| `singleton_id` | Primary key and single-row identifier |
| `business_name` | Business name |
| `contact_number` | Business contact number |
| `currency_code` | Currency, default INR |
| `timezone` | Business timezone, default Asia/Kolkata |
| `created_at` | Record creation timestamp |
| `updated_at` | Last update timestamp |

Important constraints:

- Only one row is permitted.
- `singleton_id` must equal `1`.
- Business name cannot be blank.
- Contact number cannot be blank.

### 6.12 audit_log

**Purpose:** Maintains records of important system actions.

The audit log will support operational traceability.

It will be used for important actions such as administrative changes and other operations that require an audit trail.

The exact audit event structure and fields will be finalized during implementation.

## 7. Important Relationships

The approved logical relationships include:

```text
customer
   |
   +------ orders
              |
              +------ order_item
              |
              +------ order_instruction
              |
              +------ menu
              |
              +------ bill (optional association)

catalog_item
   |
   +------ item_meal_slot

customer
   |
   +------ bill
   |
   +------ payment
              |
              +------ bill (optional association)

admin
   |
   +------ administrative operations

business_settings
   |
   +------ single business configuration

audit_log
   |
   +------ records important system actions
```

This diagram illustrates logical relationships only.

Exact cardinalities, foreign keys, payment-allocation relationships and delete/update rules will be finalized during detailed schema design.

## 8. Critical Database Invariants

These rules must be protected by the database and backend wherever appropriate.

### 8.1 Customer and Menu Order Uniqueness

A customer must not have multiple orders for the same menu.

Constraint:

`UNIQUE(customer_id, menu_id)`

### 8.2 Idempotency

Order submission must support an idempotency key with a unique constraint.

This protects against accidental duplicate submissions caused by retries.

The exact idempotency-key scope, retention and uniqueness rules must be finalized during implementation.

### 8.3 Billing Protection

The approved billing invariant is:

`orders.bill_id IS NULL` means the order is unbilled.

An order associated with a bill must not be included in another billing operation.

### 8.4 Historical Price Preservation

Order items must store historical snapshots of:

- Item name.
- Unit price.
- Quantity.
- Line total.

Current catalog changes must not rewrite historical order records.

### 8.5 Billing Period Uniqueness

A customer must not receive duplicate bills for the same billing period.

Constraint:

`UNIQUE(customer_id, period_start, period_end)`

### 8.6 Payment Ownership

Every payment must belong to a customer.

A payment may optionally reference a bill.

Advance payments without a bill association must remain available as customer credit until allocated.

The payment allocation design must ensure that no payment amount or credit is applied more than once.

## 9. Database Migration Strategy

Flyway manages database schema changes.

Migration directory:

`backend/src/main/resources/db/migration/`

Naming convention:

`V1__create_foundation_tables.sql`

Future migrations will use incrementing versions, for example:

- `V2__create_catalog_tables.sql`
- `V3__create_menu_tables.sql`
- `V4__create_order_tables.sql`

These names are illustrative. Actual migration filenames and contents will be decided when each migration is implemented.

Migration rules:

1. Never silently modify an already-applied migration.
2. Create a new migration for schema changes.
3. Test migrations before relying on them.
4. Keep schema changes consistent with the approved business requirements.
5. Verify PostgreSQL-specific constraints and behavior.

## 10. Financial Data Accuracy

Financial data must be handled carefully.

Requirements:

- Use PostgreSQL `NUMERIC` for money.
- Use Java `BigDecimal` for calculations.
- Avoid floating-point types for financial calculations.
- Preserve historical order-item prices.
- Maintain complete payment history.
- Track advance credits and their allocations.
- Use database transactions for billing and payment operations.
- Prevent duplicate billing and duplicate credit allocation.
- Preserve partial payment and credit-allocation history.
- Restrict financial information to admin/owner access.

## 11. Database Backup and Recovery

The PostgreSQL database contains customer, order and financial information.

Regular backups are mandatory.

The backup approach must support:

- Database backup creation.
- Backup storage separate from the live database.
- Restoration when required.
- Periodic verification that backups can be restored.

The exact backup schedule and storage location will be finalized before production deployment.

## 12. Open Design Items

The following details must be finalized before the corresponding database implementation:

1. How selected catalog items are represented for each daily menu without introducing an unapproved `menu_item` table.
2. Exact column definitions, data types, indexes and constraints for the remaining planned tables.
3. Detailed representation of advance-credit allocations, including partial allocations and their history.
4. Whether the payment-to-bill relationship requires a separate allocation structure.
5. Exact audit event structure and fields.
6. Foreign-key deletion and update policies.
7. Idempotency-key scope, retention and uniqueness rules.

These items must be resolved deliberately rather than by introducing undocumented schema changes.

The approved 12-table logical design remains unchanged until any proposed modification is explicitly discussed and approved.

---

**Document Status:** Approved logical database design baseline
**Project:** TiffinFlow
**Database:** PostgreSQL 18.7
**Migration Management:** Flyway
**Last Updated:** 10 December 2026