# TiffinFlow — Business Requirements

## 1. Purpose

TiffinFlow is a mobile-first web application for managing a home-based tiffin service serving approximately 30–40 customers.

The application will replace the existing manual process of collecting orders through WhatsApp and managing monthly billing manually.

The system will provide two interfaces:

1. Customer Interface
2. Admin / Owner Dashboard

The primary objective is to simplify daily operations while maintaining accurate order records, delivery tracking, billing and payment history.

## 2. User Roles

### 2.1 Customer

Customers will be able to:

- Register using their details.
- Log in securely.
- View available menus.
- Place orders for available menus.
- Select main tiffin options and additional items.
- Add comments or special instructions.
- Edit eligible orders.
- Cancel eligible orders.
- View their own order information and delivery status.

Customers must not be able to access another customer's information.

**Important:** Customers must never see item prices, order prices, bills or billing amounts in V1.

Customers must not be able to view bills, order charges, payment records, advance credits, outstanding balances or any other financial information. All billing and payment information is restricted to the admin/owner.

### 2.2 Admin / Owner

The admin/owner will have management access to the application.

The owner will be able to:

- Manage customer accounts.
- Reset a customer's four-digit PIN.
- Configure catalog items.
- Configure meal slots for catalog items.
- Create and manage daily menus.
- View and manage customer orders.
- Stop accepting orders for a menu.
- Update delivery status.
- Generate monthly bills.
- Generate customer statements for selected date ranges.
- Record manual payments.
- Manage advance payment credits.
- View payment history.
- Generate kitchen reports.
- Export reports to PDF and Excel.

## 3. Customer Management

### 3.1 Customer Registration

Customer registration will collect:

- Full name.
- Mobile number.
- Four-digit PIN.
- Flat number.
- Required consent to the applicable privacy notice.

Registration will be self-service and automatically approved.

### 3.2 Customer Identification

- Mobile number is the customer's login identifier.
- Mobile numbers must be stored in normalized form.
- A mobile number must be unique.
- Flat number is the primary identifier used by the owner for day-to-day customer management.
- Multiple customers may share the same flat number.

### 3.3 Customer Account Management

The owner can deactivate a customer account.

Before deactivation, the system must offer the owner the opportunity to generate a final statement.

Deactivation must not silently remove historical orders, bills or payments.

The owner must also be able to reset a customer's four-digit PIN when required.

### 3.4 Privacy and Consent

- Registration must include a consent notice.
- The system must record when consent was accepted and which notice version was accepted.
- Customer information must be protected.
- Customers must only access their own permitted information.
- The system must support appropriate account deactivation and data deletion handling.

## 4. Meal Slots and Catalog Management

### 4.1 Meal Slots

The system will support exactly three meal slots:

- BREAKFAST
- LUNCH
- DINNER

### 4.2 Central Catalog

The owner will configure catalog items centrally.

The catalog will support two item kinds:

- MAIN — primary tiffin options.
- EXTRA — additional items.

Catalog items can be associated with one or more supported meal slots.

The same catalog item can be reused when preparing menus on different dates.

### 4.3 Pricing

- Item prices are configured and managed by the owner.
- Customers must never see prices.
- Prices must be stored accurately using appropriate decimal types.
- Historical order prices must remain unchanged even if catalog prices are updated later.

## 5. Daily Menu Management

### 5.1 Menu Creation

The owner can create menus for specific dates and meal slots.

Business rules:

- One menu per date and meal slot.
- A menu belongs to one of the three supported meal slots.
- Menus use centrally configured catalog items.
- The owner controls which items are available on each menu.

### 5.2 Menu Availability

- Customers can view available menus.
- The owner can stop accepting orders for an individual menu.
- There is no fixed system-wide order cutoff time.
- The owner controls ordering availability.

A stopped menu must not accept new orders.

## 6. Order Management

### 6.1 Order Placement

Customers can place an order for an available menu.

An order can contain:

- Main tiffin option.
- Additional items.
- Quantities.
- Optional free-text comments or special instructions.

Business rules:

- One order per customer per menu.
- Duplicate orders for the same customer and menu must not be created.
- Customers should update quantities on their existing order rather than submit duplicate orders.
- Order details must be associated with the correct customer and menu.
- The customer's flat number at the time of order placement must be copied onto the order as a snapshot.
- Later changes to the customer's flat number must not change the flat number recorded on historical orders.

### 6.2 Order Editing and Cancellation

Customers can edit or cancel eligible orders.

An order remains editable or cancellable until:

- It has been marked as delivered, or
- The owner has stopped ordering for its menu.

The system must enforce these conditions on the backend, not only through frontend controls.

### 6.3 Order Comments

- Customers can enter free-text comments or special instructions.
- Comments must be stored exactly as submitted.
- The application must not silently rewrite, interpret or modify customer comments.

### 6.4 Historical Price Snapshots

Each order item must preserve:

- Item name at the time of ordering.
- Unit price at the time of ordering.
- Quantity.
- Calculated line total.

Changing a catalog item's name or price must not modify historical order records.

## 7. Delivery Management

The system will track delivery status for orders.

Supported delivery statuses:

| Status | Meaning |
|---|---|
| NOT_DELIVERED | Order has not yet been marked as delivered |
| DELIVERED | Order has been delivered |

New orders will default to:

`NOT_DELIVERED`

The owner can update the delivery status.

A delivered order cannot be edited or cancelled by the customer.

## 8. Billing Management

### 8.1 Monthly Billing

The owner can generate bills for a selected customer and billing period.

The billing process must include eligible unbilled orders within the selected period.

### 8.2 Prevent Duplicate Billing

- An order must never be billed twice.
- The system must identify which orders have already been billed.
- Repeating a billing operation must not create duplicate charges.
- Previously billed orders must be excluded from future billing runs unless an explicitly designed correction process is introduced.

### 8.3 Historical Accuracy

- Billing must use historical order-item price snapshots.
- Changes to current catalog prices must not affect previous orders or bills.
- Financial calculations must use accurate decimal arithmetic.

### 8.4 Customer Statements

The owner must be able to generate customer statements for:

- A monthly billing period.
- Any arbitrary start and end date.

Statements should present the relevant order charges, payments and outstanding balance.

### 8.5 Customer Deactivation

Before deactivating a customer, the owner must be offered the opportunity to generate a final statement.

Historical financial records must remain available to the owner.

## 9. Payment Management

### 9.1 Manual Payment Methods

V1 will support manual payment recording.

Supported methods:

- CASH
- UPI
- OTHER

No online payment gateway will be integrated in V1.

### 9.2 Partial Payments

Customers may make partial payments against outstanding amounts.

The system must maintain accurate payment history and outstanding balances.

### 9.3 Advance Payments

The system must support advance payments.

Business rules:

- Advance payments may be recorded even when no current bill is outstanding.
- Unallocated advance credits must carry forward.
- Available advance credits can be adjusted against future bills.
- The system must maintain a complete history of payments and credit adjustments.
- A payment or credit must not be applied more than once.

### 9.4 Outstanding Balance

Outstanding balance is calculated as:

`Outstanding = Billed Amount - Payments Applied`

Any unallocated advance credit must be tracked separately until it is applied to a bill.

## 10. Reports and Kitchen Management

### 10.1 Daily Kitchen Summary

The owner must be able to generate a kitchen preparation summary.

The report must support:

- Date filtering.
- Meal-slot filtering.
- Aggregated item quantities.
- Printing.
- PDF export.
- Excel export.

Kitchen totals must be calculated from order-item quantities, not from menu configuration alone.

### 10.2 Customer Statements and Reports

The owner must be able to generate customer statements and review relevant order and payment records.

Reports must preserve accurate historical information.

## 11. Data Isolation and Security Requirements

- Customers must only access their own permitted data.
- Admin users have management access.
- Customer authentication will use mobile number and a four-digit PIN.
- PINs must be stored as BCrypt hashes, never as plain text.
- Admin passwords must be stored securely as hashes.
- Authentication must use JWT-based security.
- Login attempts must be protected through rate limiting and lockout controls.
- Backend validation and authorization must enforce business rules.
- Sensitive credentials must never be committed to Git.
- Financial records, including bills, payments, advance credits and outstanding balances, must only be accessible to admin users.
- Customers must not be able to access financial records through APIs or direct requests.

## 12. Audit and Reliability Requirements

The system must be designed to protect important operational and financial records.

Requirements include:

- Maintain audit records for important administrative actions.
- Use database transactions for critical order and financial operations.
- Prevent duplicate order and billing operations.
- Preserve historical order and payment information.
- Maintain reliable database backups.
- Provide centralized error handling and structured application logging.

## 13. Language, Currency and Timezone

| Setting | Requirement |
|---|---|
| Application language | English |
| Currency | INR |
| Timezone | Asia/Kolkata |
| Customer pricing visibility | Hidden |
| Interface | Mobile-first web application |

Hindi and Marathi interfaces are outside V1 scope.

## 14. WhatsApp and AI Scope

### V1

- No WhatsApp API integration.
- No automated WhatsApp messaging.
- No AI-based order processing.
- Existing WhatsApp groups may continue to be used by the owner to share the application ordering link.

### Future Scope

Future AI-assisted interpretation of customer comments may be considered.

However:

- Comments must be stored as originally submitted.
- AI must never independently change order quantities.
- AI must never change item prices.
- AI must never modify billing calculations.
- AI and WhatsApp integrations must remain outside the critical order and billing workflow.

## 15. V1 Exclusions

The following features are explicitly excluded from the initial version:

1. WhatsApp API integration.
2. AI features.
3. Online payment gateway.
4. Subscription management.
5. Analytics features.
6. Hindi and Marathi user interfaces.
7. Customer-visible prices.
8. Customer-facing bills.
9. Customer access to payment records, advance credits or outstanding balances.

These exclusions must not be introduced into V1 without discussing the scope change first.

## 16. Core Business Rules Summary

| No. | Business Rule |
|---:|---|
| 1 | Three meal slots: BREAKFAST, LUNCH and DINNER |
| 2 | One menu per date and meal slot |
| 3 | Catalog items are centrally configured |
| 4 | Customers never see prices |
| 5 | One order per customer per menu |
| 6 | No fixed order cutoff time |
| 7 | Owner can stop orders for a menu |
| 8 | Customers can edit or cancel eligible orders |
| 9 | Comments are stored exactly as submitted |
| 10 | Delivery statuses are NOT_DELIVERED and DELIVERED |
| 11 | Historical order prices are preserved |
| 12 | Billing uses eligible unbilled orders |
| 13 | An order must never be billed twice |
| 14 | Manual payment methods are CASH, UPI and OTHER |
| 15 | Partial and advance payments are supported |
| 16 | Unallocated advance credits carry forward |
| 17 | Complete payment history is maintained |
| 18 | Customers can access only their own permitted information |
| 19 | Admin has full management access |
| 20 | V1 excludes WhatsApp, AI and online payment gateway integration |
| 21 | Flat number is snapshotted onto each order at placement time |
| 22 | Owner can reset a customer's four-digit PIN |
| 23 | Billing and payment information is restricted to admin users |

---

**Document Status:** Approved business requirements baseline
**Project:** TiffinFlow
**Scope:** Version 1 (V1)
**Last Updated:** 10 December 2026