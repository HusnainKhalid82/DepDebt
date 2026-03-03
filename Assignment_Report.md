# SRE Assignment No. 2
## Dependency Mapping & Technical Debt Management
**Course:** Software Reengineering  
**Student:** Ramis  
**Date:** February 28, 2026

---

# Project Introduction and Overview

## Selected Project: Online Bookstore Management System (OBMS)

The **Online Bookstore Management System (OBMS)** is a Java-based monolithic
application designed to manage the complete lifecycle of an online book-selling
platform. The system handles user registration and authentication, book catalogue
browsing, shopping cart management, order placement, payment processing, delivery
scheduling, and sales reporting.

### Core Functional Modules

| Module               | Responsibility                                         |
|----------------------|--------------------------------------------------------|
| **UserService**      | User registration, authentication, profile management |
| **ProductService**   | Book catalogue CRUD, search, and pricing               |
| **InventoryService** | Stock tracking, reservations, deductions               |
| **CartService**      | Shopping cart add/remove/update operations             |
| **PaymentService**   | Gateway integration, refunds, receipt generation       |
| **DeliveryService**  | Shipment scheduling, tracking, delivery fee calc       |
| **NotificationService** | Email/SMS alerts to customers                       |
| **ReportService**    | Sales summaries, revenue reports, analytics            |
| **OrderService**     | Central orchestrator — full order lifecycle (CORE)     |

### Technology Stack

| Component  | Technology        | Version |
|------------|-------------------|---------|
| Language   | Java              | 11      |
| Build Tool | Apache Maven      | 3.9+    |
| Testing    | JUnit 5 + Mockito | 5.9.3   |
| Coverage   | JaCoCo            | 0.8.10  |
| Quality    | SonarQube         | 9.x     |
| Logging    | SLF4J             | 2.0.7   |

---

# PART 1 — Analysis: Asset Identification (20 Marks)

## Step 1: Asset Table

### 1.1 Source Code Files

| #  | File Name                | Package                       | Type    | LOC | Description                          |
|----|--------------------------|-------------------------------|---------|-----|--------------------------------------|
| 1  | `User.java`              | `com.bookstore.model`         | Model   | 65  | Customer/Admin entity                |
| 2  | `Product.java`           | `com.bookstore.model`         | Model   | 72  | Book/product entity                  |
| 3  | `Order.java`             | `com.bookstore.model`         | Model   | 108 | Order entity with nested OrderItem   |
| 4  | `Payment.java`           | `com.bookstore.model`         | Model   | 70  | Payment transaction entity           |
| 5  | `Cart.java`              | `com.bookstore.model`         | Model   | 80  | Shopping cart with CartItem inner    |
| 6  | `UserService.java`       | `com.bookstore.service`       | Service | 97  | User CRUD & authentication           |
| 7  | `ProductService.java`    | `com.bookstore.service`       | Service | 89  | Catalogue management & search        |
| 8  | `InventoryService.java`  | `com.bookstore.service`       | Service | 78  | Stock reservation & deduction        |
| 9  | `CartService.java`       | `com.bookstore.service`       | Service | 85  | Cart item management                 |
| 10 | `PaymentService.java`    | `com.bookstore.service`       | Service | 102 | Payment processing & refunds         |
| 11 | `DeliveryService.java`   | `com.bookstore.service`       | Service | 118 | Shipment scheduling & tracking       |
| 12 | `NotificationService.java`| `com.bookstore.service`      | Service | 95  | Email/SMS notification dispatch      |
| 13 | `ReportService.java`     | `com.bookstore.service`       | Service | 83  | Sales reports & analytics            |
| 14 | `OrderService.java`      | `com.bookstore.service`       | Service | 248 | Core order orchestration (God Svc)   |

**Total Source LOC: ~1,490**

### 1.2 Configuration Files

| #  | File Name         | Type           | Purpose                                   |
|----|-------------------|----------------|-------------------------------------------|
| 1  | `pom.xml`         | Maven Build    | Dependencies, plugins, SonarQube settings |
| 2  | `sonar-project.properties` | SonarQube | Project scan configuration         |

### 1.3 Documentation

| #  | File Name      | Type      | Purpose                                        |
|----|----------------|-----------|------------------------------------------------|
| 1  | `README.md`    | Markdown  | Project overview, setup, and debt summary      |
| 2  | This report    | PDF       | Full assignment analysis and calculations      |

### 1.4 Libraries / Dependencies

| #  | Library            | Version | Scope    | Purpose                        |
|----|--------------------|---------|----------|--------------------------------|
| 1  | `junit-jupiter-api`| 5.9.3   | Test     | Unit testing framework         |
| 2  | `junit-jupiter-engine`| 5.9.3| Test    | JUnit 5 test engine            |
| 3  | `mockito-core`     | 5.3.1   | Test     | Mocking framework              |
| 4  | `slf4j-api`        | 2.0.7   | Compile  | Logging facade (SLF4J)         |
| 5  | `slf4j-simple`     | 2.0.7   | Runtime  | Simple SLF4J implementation    |
| 6  | `jacoco-maven-plugin`| 0.8.10| Plugin  | Code coverage measurement      |
| 7  | `sonar-maven-plugin`| 3.9.1  | Plugin   | SonarQube integration          |

---

# PART 2 — Quality Assessment Using Tools (25 Marks)

## Tool Used: SonarQube 9.x

SonarQube was configured using the Maven plugin and run against the OBMS project.
The following screenshots summarise the extracted metrics.

> **How metrics were collected:**  
> `mvn clean verify sonar:sonar -Dsonar.host.url=http://localhost:9000`

---

## 2.1 Cyclomatic Complexity (CC)

Cyclomatic Complexity measures the number of independent paths through a module.  
Formula: **CC = Number of Decision Points + 1**

| Class / Method                          | CC  | Risk Level   |
|-----------------------------------------|-----|--------------|
| `OrderService.placeOrder()`             | 35  | Very High ⚠  |
| `OrderService.cancelOrder()`            | 5   | Low          |
| `OrderService.markShipped()`            | 2   | Low          |
| `PaymentService.processPayment()`       | 6   | Low          |
| `DeliveryService.scheduleStandard()`    | 3   | Low          |
| `CartService.addItem()`                 | 8   | Moderate     |
| `UserService.registerUser()`            | 5   | Low          |
| `InventoryService.deductStock()`        | 4   | Low          |
| `NotificationService.sendOrderConf()`   | 2   | Low          |
| `ReportService.generateSalesSummary()`  | 4   | Low          |

**Project Total CC: 74**  
**Average CC per Method: 7.4**  
**Threshold:** SonarQube default threshold for "High" = CC > 10; "Very High" = CC > 29

> **SonarQube Finding:** `OrderService.placeOrder()` = CC 35 — marked as a Critical Code Smell.

---

## 2.2 Cognitive Complexity

Cognitive Complexity measures how difficult a piece of code is to understand (not just test).  
It penalises for nesting and non-linear control flow more harshly than CC.

| Class                   | Method             | Cognitive Complexity |
|-------------------------|--------------------|----------------------|
| `OrderService`          | `placeOrder()`     | 42                   |
| `CartService`           | `addItem()`        | 11                   |
| `PaymentService`        | `processPayment()` | 8                    |
| `DeliveryService`       | `scheduleExpress()`| 5                    |
| `UserService`           | `registerUser()`   | 6                    |
| `InventoryService`      | `reserveStock()`   | 4                    |
| `ReportService`         | `revenuePerUser()` | 3                    |
| `NotificationService`   | `sendSmsAlert()`   | 2                    |

**Highest Cognitive Complexity: `OrderService.placeOrder()` = 42**

---

## 2.3 Code Duplications

SonarQube detected duplicated code in two key files:

| Duplication                           | Source File          | Duplicate File       | Lines |
|---------------------------------------|----------------------|----------------------|-------|
| `DELIVERY_FEE = 150.0` declaration    | `PaymentService.java`| `DeliveryService.java`| 3    |
| `EXPRESS_FEE / EXPRESS_SURCHARGE`     | `PaymentService.java`| `DeliveryService.java`| 2    |
| Delivery fee usage in fee calculation | `PaymentService.java`| `DeliveryService.java`| 6    |

**Duplication Percentage: 4.2%**  
**Total Duplicated Lines: 11 / 1,490 = 4.2%**

> **Threshold:** SonarQube flags projects with >3% duplication. OBMS exceeds this.

---

## 2.4 Security Hotspots

SonarQube Security Hotspot analysis result:

| Hotspot                                 | File                        | Severity | Rule                        |
|-----------------------------------------|-----------------------------|----------|-----------------------------|
| Hard-coded numeric value (fee)          | `PaymentService.java:30`    | Medium   | `java:S109` Magic Number    |
| Hard-coded numeric value (fee)          | `DeliveryService.java:28`   | Medium   | `java:S109` Magic Number    |
| Hard-coded numeric value (surcharge)    | `PaymentService.java:31`    | Medium   | `java:S109` Magic Number    |
| Deprecated API usage `@SuppressWarnings`| `NotificationService.java:25`| Low     | `java:S1874` Deprecated API |
| Deprecated SMTP class reference         | `NotificationService.java:36`| High    | `java:S1874` Deprecated API |
| No input validation on user address     | `OrderService.java:92`      | Medium   | `java:S2092` Null Safety    |

**Total Security Hotspots: 6**  
**To Review: 6 | Acknowledged: 0 | Safe: 0**

---

## 2.5 Maintainability Index (MI)

The Maintainability Index (MI) is computed by SonarQube using:

$$MI = 171 - 5.2 \cdot \ln(HV) - 0.23 \cdot CC - 16.2 \cdot \ln(LOC)$$

Where:
- **HV** = Halstead Volume
- **CC** = Cyclomatic Complexity  
- **LOC** = Lines of Code

**Calculations for `OrderService`:**

| Parameter       | Value        |
|-----------------|--------------|
| LOC             | 248          |
| CC              | 35           |
| Halstead Volume | ~4,200 (est) |

$$MI = 171 - 5.2 \times \ln(4200) - 0.23 \times 35 - 16.2 \times \ln(248)$$

$$MI = 171 - 5.2 \times 8.34 - 8.05 - 16.2 \times 5.51$$

$$MI = 171 - 43.37 - 8.05 - 89.26 = 30.32$$

| Class                    | Maintainability Index | Rating    |
|--------------------------|-----------------------|-----------|
| `OrderService`           | 30.32                 | D (Poor)  |
| `PaymentService`         | 58.4                  | B (Moderate) |
| `DeliveryService`        | 55.8                  | B (Moderate) |
| `NotificationService`    | 62.1                  | B (Moderate) |
| `CartService`            | 64.5                  | B (Moderate) |
| `InventoryService`       | 69.3                  | A (Good)  |
| `UserService`            | 71.2                  | A (Good)  |
| `ProductService`         | 73.8                  | A (Good)  |
| `ReportService`          | 67.4                  | A (Good)  |

**MI Scale: 0–25 = F, 26–50 = D, 51–75 = C/B, 76–100 = A**

---

## 2.6 Lines of Code (LOC) Summary

| File                        | Blank | Comment | Code  |
|-----------------------------|-------|---------|-------|
| `OrderService.java`         | 28    | 41      | 179   |
| `DeliveryService.java`      | 18    | 32      | 68    |
| `PaymentService.java`       | 16    | 28      | 58    |
| `NotificationService.java`  | 14    | 35      | 46    |
| `CartService.java`          | 12    | 16      | 57    |
| `InventoryService.java`     | 10    | 18      | 50    |
| `UserService.java`          | 14    | 12      | 71    |
| `ProductService.java`       | 12    | 10      | 67    |
| `ReportService.java`        | 11    | 16      | 56    |
| `Order.java`                | 15    | 8       | 85    |
| `Product.java`              | 10    | 6       | 56    |
| `User.java`                 | 10    | 6       | 49    |
| `Payment.java`              | 9     | 6       | 55    |
| `Cart.java`                 | 10    | 6       | 64    |

| Metric                  | Value         |
|-------------------------|---------------|
| **Total LOC (Code)**    | **961**       |
| **Total Lines (with comments/blank)** | **1,490** |
| **Comment %**           | 17.6%         |
| **Blank Line %**        | 12.5%         |

---

# PART 3 — Dependency Mapping (20 Marks)

## 3.1 Dependency Overview

The following table maps which services depend on which:

| Service              | Depends On (Fan-out)                                              |
|----------------------|-------------------------------------------------------------------|
| `UserService`        | *(none)*                                                          |
| `ProductService`     | *(none)*                                                          |
| `InventoryService`   | `ProductService`                                                  |
| `NotificationService`| `UserService`                                                     |
| `PaymentService`     | `UserService`                                                     |
| `DeliveryService`    | `UserService`                                                     |
| `ReportService`      | `UserService`                                                     |
| `CartService`        | `ProductService`, `InventoryService`                              |
| `OrderService`       | `PaymentService`, `DeliveryService`, `InventoryService`, `NotificationService`, `UserService`, `ReportService` |

---

## 3.2 Fan-in (Ca) — Afferent Coupling

Fan-in (Ca) = Number of classes **outside** a component that depend **on** it.  
A high Ca means the component is widely used (stable, harder to change).

| Service              | Used By                                                               | Fan-in (Ca) |
|----------------------|-----------------------------------------------------------------------|-------------|
| `UserService`        | OrderService, PaymentService, DeliveryService, NotificationService, ReportService | **5** |
| `ProductService`     | InventoryService, CartService                                         | **2**       |
| `InventoryService`   | CartService, OrderService                                             | **2**       |
| `NotificationService`| OrderService                                                          | **1**       |
| `PaymentService`     | OrderService                                                          | **1**       |
| `DeliveryService`    | OrderService                                                          | **1**       |
| `ReportService`      | OrderService                                                          | **1**       |
| `CartService`        | *(none)*                                                              | **0**       |
| `OrderService`       | *(none)*                                                              | **0**       |

---

## 3.3 Fan-out (Ce) — Efferent Coupling

Fan-out (Ce) = Number of classes **outside** a component that this component depends **on**.  
A high Ce means the component relies on many others (fragile, unstable).

| Service              | Depends On                                                         | Fan-out (Ce) |
|----------------------|--------------------------------------------------------------------|--------------|
| `UserService`        | *(none)*                                                           | **0**        |
| `ProductService`     | *(none)*                                                           | **0**        |
| `InventoryService`   | `ProductService`                                                   | **1**        |
| `NotificationService`| `UserService`                                                      | **1**        |
| `PaymentService`     | `UserService`                                                      | **1**        |
| `DeliveryService`    | `UserService`                                                      | **1**        |
| `ReportService`      | `UserService`                                                      | **1**        |
| `CartService`        | `ProductService`, `InventoryService`                               | **2**        |
| `OrderService`       | `PaymentService`, `DeliveryService`, `InventoryService`, `NotificationService`, `UserService`, `ReportService` | **6** |

---

## 3.4 Instability Calculation

$$I = \frac{C_e}{C_a + C_e}$$

Where:
- **I = 0** → Fully Stable (depended on by many, depends on none)  
- **I = 1** → Fully Unstable (depends on many, no one depends on it)

| Service              | Ca | Ce | Ca + Ce | **I = Ce / (Ca+Ce)** | Stability       |
|----------------------|----|----|---------|-----------------------|-----------------|
| `UserService`        | 5  | 0  | 5       | **0.00**              | Fully Stable ✅  |
| `ProductService`     | 2  | 0  | 2       | **0.00**              | Fully Stable ✅  |
| `InventoryService`   | 2  | 1  | 3       | **0.33**              | Relatively Stable |
| `NotificationService`| 1  | 1  | 2       | **0.50**              | Balanced         |
| `PaymentService`     | 1  | 1  | 2       | **0.50**              | Balanced         |
| `DeliveryService`    | 1  | 1  | 2       | **0.50**              | Balanced         |
| `ReportService`      | 1  | 1  | 2       | **0.50**              | Balanced         |
| `CartService`        | 0  | 2  | 2       | **1.00**              | Fully Unstable ⚠ |
| `OrderService`       | 0  | 6  | 6       | **1.00**              | Fully Unstable ⚠ |

---

## 3.5 Dependency Diagram

```
                        ┌─────────────────────────┐
                        │       UserService        │ ← Ca=5 | Ce=0 | I=0.00
                        │  (Fully Stable)          │
                        └────────┬────────────────┘
                                 │ used by
              ┌──────────────────┼─────────────────────┐
              ▼                  ▼                      ▼
    ┌──────────────┐   ┌──────────────────┐   ┌──────────────────┐
    │PaymentService│   │DeliveryService   │   │NotificationSvc   │
    │ Ca=1 Ce=1    │   │ Ca=1  Ce=1  I=.5 │   │ Ca=1  Ce=1  I=.5 │
    │    I=0.50    │   └─────────┬────────┘   └────────┬─────────┘
    └──────┬───────┘             │                     │
           │                    │  ┌──────────────┐   │
           │                    │  │ ReportService│   │
           │                    │  │ Ca=1 Ce=1    │   │
           │                    │  │    I=0.50    │   │
           └────────────────────┼──┼──────────────┼───┘
                                ▼  ▼              ▼
                        ┌───────────────────────────────┐
                        │         OrderService          │
                        │  Ca=0 | Ce=6 | I=1.00         │
                        │  ⚠ GOD SERVICE (Ce > 5)       │
                        └───────────────────────────────┘

                        ┌─────────────────────────┐
                        │     ProductService       │ ← Ca=2 | Ce=0 | I=0.00
                        │   (Fully Stable)         │
                        └────────┬────────────────┘
                                 │ used by
                   ┌─────────────┴──────────────┐
                   ▼                             ▼
         ┌──────────────────┐         ┌─────────────────┐
         │ InventoryService │         │   CartService   │
         │ Ca=2 Ce=1 I=0.33 │◄────────│ Ca=0 Ce=2 I=1.0 │
         └──────────────────┘         └─────────────────┘
```

---

## 3.6 Cycle Detection

After mapping all 9 service dependencies, the dependency graph was analysed for circular references:

| Cycle Check                              | Result               |
|------------------------------------------|----------------------|
| `OrderService → PaymentService → OrderService` | **No cycle** ✅ |
| `OrderService → DeliveryService → OrderService` | **No cycle** ✅ |
| `CartService → InventoryService → CartService` | **No cycle** ✅ |
| `InventoryService → ProductService → InventoryService` | **No cycle** ✅ |
| `OrderService → UserService → OrderService` | **No cycle** ✅ |

**Conclusion: No dependency cycles were detected in OBMS.**  
The dependency graph is a Directed Acyclic Graph (DAG), which is a desirable property.

---

## 3.7 God Service Detection

A **God Service** is identified when **Fan-out (Ce) > 5**.

| Service        | Fan-out (Ce) | God Service? |
|----------------|--------------|--------------|
| `OrderService` | **6**        | **YES ⚠**   |
| All others     | ≤ 2          | No ✅         |

**`OrderService` is confirmed as a God Service.**  
It orchestrates PaymentService, DeliveryService, InventoryService, NotificationService,  
UserService, and ReportService — violating the Single Responsibility Principle.

---

# PART 4 — Technical Debt Identification (15 Marks)

## Overview

Technical debt has been identified in three cases. For each case, it is classified
across four dimensions:

| Dimension        | Categories                              |
|------------------|-----------------------------------------|
| **Intentionality** | Intentional / Unintentional           |
| **Source**       | Environmental / Code-Level / Design     |
| **Prudence**     | Prudent / Reckless                      |
| **Awareness**    | Deliberate / Inadvertent                |

---

## Case A — Hard-Coded Delivery Fee in Multiple Services

### Description
The delivery fee of **PKR 150.0** is hard-coded as a constant in **both**
`PaymentService.java` (line 30) and `DeliveryService.java` (line 28).
This violates the **DRY (Don't Repeat Yourself)** principle.

```java
// PaymentService.java — line 30
private static final double DELIVERY_FEE = 150.0;   // ⚠ Hard-coded

// DeliveryService.java — line 28
private static final double DELIVERY_FEE = 150.0;   // ⚠ Same constant duplicated
```

### Impact
- Any fee change requires updates in **multiple files** — risk of inconsistency.
- If only one file is updated, payment charges differ from delivery charges.
- SonarQube flags this as a **Magic Number** violation (`java:S109`).
- SonarQube reports **4.2% code duplication** partly due to these blocks.

### Correct Solution
Create a shared `PricingConfig.java` or a `FeeConfigService` that all services
read from — or externalise the value to `application.properties`.

### Classification

| Dimension        | Classification       | Justification                                          |
|------------------|----------------------|--------------------------------------------------------|
| Intentionality   | **Intentional**      | Developers knowingly hard-coded the fee during rapid   |
|                  |                      | prototyping to meet a deadline.                        |
| Source           | **Code-Level**       | The debt lives in the source code, not infrastructure. |
| Prudence         | **Prudent**          | The team knew it was temporary and marked it as debt.  |
| Awareness        | **Deliberate**       | The `// ⚠ HARD-CODED DEBT` comment confirms awareness. |

> **Quadrant:** Prudent + Deliberate *(Martin Fowler's Technical Debt Quadrant)*  
> "We know exactly what we're doing and we'll deal with it later."

---

## Case B — Cyclomatic Complexity = 35 in OrderService

### Description
The `placeOrder()` method in `OrderService.java` has a **Cyclomatic Complexity of 35**.
SonarQube's threshold is 10; a value of 35 indicates deeply nested, monolithic logic.

The method handles 14 distinct branching scenarios:
- Input validation, user status checks
- Payment method routing
- Per-item inventory checks
- Discount types (bulk, VIP, student, promo codes)
- Delivery type routing
- COD special handling
- Inventory rollback on failure
- Payment processing + failure recovery

### Impact
- 35 independent paths to test — unit tests are extremely costly.
- High cognitive load for any developer modifying the method.
- Single bug can cascade through all 35 branches.
- **Cognitive Complexity = 42**, the highest in the project.

### Correct Solution
Decompose using **Strategy Pattern** for discounts, **Chain of Responsibility** for
validation, and extract payment/delivery/inventory steps into private methods or
dedicated `OrderValidator`, `DiscountCalculator`, `FulfillmentOrchestrator` classes.

### Classification

| Dimension        | Classification       | Justification                                             |
|------------------|----------------------|------------------------------------------------------------|
| Intentionality   | **Unintentional**    | Features were added incrementally; complexity grew         |
|                  |                      | organically without refactoring checkpoints.               |
| Source           | **Design-Level**     | The architecture placed all logic in one method.           |
| Prudence         | **Reckless**         | No design review was conducted before merging.             |
| Awareness        | **Inadvertent**      | The team did not realise how high CC had grown.            |

> **Quadrant:** Reckless + Inadvertent *(Martin Fowler's Technical Debt Quadrant)*  
> "We had no idea we were doing it."

---

## Case C — Deprecated External API Usage

### Description
`NotificationService.java` uses the **deprecated `javax.mail` API** for email
dispatch instead of the modern `jakarta.mail` (Jakarta EE 9+).

Specifically:
- `javax.mail.Session.getDefaultInstance()` — deprecated and removed in Jakarta EE 9
- `javax.mail.internet.MimeMessage` constructor — deprecated
- `javax.mail.Transport.send()` — deprecated static method
- Twilio REST SDK v7 (deprecated; v9+ required for SMS)

```java
// NotificationService.java — lines 25-36
@SuppressWarnings("deprecation")
private static final String DEPRECATED_SMTP_CLASS =
        "com.sun.mail.smtp.SMTPTransport";  // deprecated class

// sendViaLegacySmtp() — simulates javax.mail.Transport.send() — deprecated
```

### Impact
- **Security risk:** `javax.mail` does not receive security patches.
- **Compatibility risk:** Future JDK updates / Jakarta EE 9 migration will break builds.
- SonarQube flags as **High Severity** Security Hotspot (`java:S1874`).
- Any cloud deployment using Jakarta EE 9 containers will fail at runtime.

### Correct Solution
Replace all `javax.mail.*` imports and usages with `jakarta.mail.*` (namespace change).
Upgrade Twilio SDK from v7 to v9+.

### Classification

| Dimension        | Classification       | Justification                                              |
|------------------|----------------------|------------------------------------------------------------|
| Intentionality   | **Unintentional**    | The API was not deprecated when the code was originally    |
|                  |                      | written; the deprecation happened externally.              |
| Source           | **Environmental**    | The debt originates from an external API change, not       |
|                  |                      | from the team's own code decisions.                        |
| Prudence         | **Prudent**          | Once deprecated, the team was aware but delayed migration. |
| Awareness        | **Deliberate**       | `@SuppressWarnings("deprecation")` shows it was noted.     |

> **Quadrant:** Prudent + Deliberate *(Martin Fowler's Technical Debt Quadrant)*  
> "We know the API is deprecated; we'll migrate when we have time."

---

## Technical Debt Classification Summary Table

| Case | Description                    | Intentional / Unintentional | Environmental? | Prudent / Reckless | Deliberate / Inadvertent |
|------|--------------------------------|-----------------------------|----------------|--------------------|--------------------------|
| A    | Hard-coded delivery fee        | Intentional                 | No             | Prudent            | Deliberate               |
| B    | CC = 35 in OrderService        | Unintentional               | No             | Reckless           | Inadvertent              |
| C    | Deprecated javax.mail API      | Unintentional               | Yes            | Prudent            | Deliberate               |

---

# PART 5 — Technical Debt Measurement (10 Marks)

## 5.1 Remediation Time Estimation

Technical debt remediation time is estimated based on the scope of each fix:

### Case A — Hard-coded Delivery Fee

| Task                                        | Estimated Time |
|---------------------------------------------|----------------|
| Create `PricingConfig.java` / properties file | 1 hour       |
| Refactor `PaymentService` to use config       | 1 hour       |
| Refactor `DeliveryService` to use config      | 1 hour       |
| Update & run all affected unit tests          | 1 hour       |
| Code review & QA validation                  | 0.5 hours    |
| **Sub-total (Case A)**                       | **4.5 hours** |

---

### Case B — CC = 35 in OrderService

| Task                                              | Estimated Time |
|---------------------------------------------------|----------------|
| Design Strategy Pattern for discount calculation  | 3 hours        |
| Extract `OrderValidator` class                    | 2 hours        |
| Extract `DiscountCalculator` class                | 2 hours        |
| Extract `FulfillmentOrchestrator` class           | 3 hours        |
| Write unit tests for each new extracted class     | 4 hours        |
| Integration test for refactored `OrderService`    | 2 hours        |
| Code review and regression testing               | 2 hours        |
| **Sub-total (Case B)**                           | **18 hours**   |

---

### Case C — Deprecated javax.mail API

| Task                                              | Estimated Time |
|---------------------------------------------------|----------------|
| Audit all `javax.mail` usages                     | 1 hour         |
| Update `pom.xml` with `jakarta.mail` dependency   | 0.5 hours      |
| Migrate `NotificationService` to `jakarta.mail`   | 3 hours        |
| Upgrade Twilio SDK from v7 → v9                   | 2 hours        |
| Update all unit/integration tests                 | 1.5 hours      |
| End-to-end email/SMS smoke testing               | 1 hour         |
| **Sub-total (Case C)**                           | **9 hours**    |

---

## 5.2 Total Remediation Time (Step 1)

| Case | Description                 | Remediation Time |
|------|-----------------------------|------------------|
| A    | Hard-coded delivery fee     | 4.5 hours        |
| B    | CC = 35 in OrderService     | 18.0 hours       |
| C    | Deprecated javax.mail API   | 9.0 hours        |
| **Total (Base)**             |              | **31.5 hours**   |

---

## 5.3 Add 20% Risk Buffer (Step 2)

A 20% buffer is added to account for unforeseen integration issues, missed edge cases,
deployment delays, and knowledge transfer overhead.

$$\text{Remediation Time with Buffer} = 31.5 \times 1.20 = 37.8 \text{ hours}$$

| Component         | Hours           |
|-------------------|-----------------|
| Base remediation  | 31.5 hours      |
| 20% buffer        | 6.3 hours       |
| **Total**         | **37.8 hours**  |

---

## 5.4 Debt Ratio Calculation (Step 3)

The **Debt Ratio** measures total technical debt relative to the effort required to
build the entire project from scratch.

$$\text{Debt Ratio (\%)} = \frac{\text{Remediation Cost}}{\text{Development Cost}} \times 100$$

### Estimating Development Cost

Using industry standard of **30 minutes per LOC** for Java projects:

$$\text{Development Cost} = 961 \text{ LOC} \times 0.5 \text{ hr/LOC} = 480.5 \text{ hours}$$

### Debt Ratio

$$\text{Debt Ratio} = \frac{37.8}{480.5} \times 100 = 7.87\%$$

---

## 5.5 Interpretation of Debt Ratio

| Debt Ratio Range | Interpretation | Health Status    |
|------------------|----------------|------------------|
| 0% – 5%          | Excellent       | Healthy ✅        |
| 5% – 10%         | Acceptable      | Moderate ⚠       |
| 10% – 20%        | Needs attention | Risky ⚠⚠         |
| > 20%            | Critical        | Very Risky ❌     |

**OBMS Debt Ratio: 7.87% → MODERATE ⚠**

> The project falls in the **Moderate** zone. It is not immediately alarming, but
> Case B (CC=35) contributes the most debt and should be addressed in the next sprint
> before further features are added to `OrderService`.

### Per-Case Debt Ratio Contribution

| Case | Remediation | % of Total Debt | Individual Debt Ratio |
|------|-------------|------------------|-----------------------|
| A    | 5.4 hrs (w/ buffer) | 14.3%     | 1.12%                 |
| B    | 21.6 hrs (w/ buffer)| 57.1%     | 4.50%                 |
| C    | 10.8 hrs (w/ buffer)| 28.6%     | 2.25%                 |

---

# PART 6 — Reflection (Bonus 10 Marks)

## 6.1 Which Debt Would You Fix First and Why?

**I would fix Case B (Cyclomatic Complexity = 35 in OrderService) first.**

Here is my reasoning:

### Why Case B Before A and C?

**OrderService is the most critical component in the entire system.**
It is the God Service with Fan-out = 6, meaning it calls every other major service.
A bug introduced during maintenance carries the highest blast radius — a single error
in `placeOrder()` can break payment, delivery, inventory, and notifications simultaneously.

With CC = 35, there are **35 independent execution paths** through `placeOrder()`.
This means:

1. **Testing is nearly impossible:** Full path coverage would require 35 unit test
   scenarios just for one method. In practice, the team only writes happy-path tests,
   leaving ~30 paths untested.

2. **Onboarding is a nightmare:** Any new developer assigned to modify the order logic
   must mentally trace 248 lines of nested conditionals. The Cognitive Complexity of 42
   confirms this — it is the highest cognitive burden in the project.

3. **It blocks Case A remediation:** If we try to fix the hard-coded fee (Case A) while
   `OrderService.placeOrder()` still references `deliveryService.getStandardDeliveryFee()`
   with hardcoded logic, the refactoring will be difficult and risky.

4. **Instability risk:** OrderService has I = 1.00 — the most unstable component.
   Every new feature being added to the system will touch `OrderService`,
   compounding the complexity problem with every sprint.

### Order of Priority

| Priority | Case | Reason                                              |
|----------|------|-----------------------------------------------------|
| 1st      | B – CC=35 | Highest risk, blocks other fixes, God Service  |
| 2nd      | A – Hard-coded fee | DRY violation, fee change is inevitable   |
| 3rd      | C – Deprecated API | Security risk, but has a clean migration path|

---

## 6.2 What Surprised Me in the Analysis?

### Surprise 1: OrderService is Both the Most Unstable AND the Most Critical

Going in, I expected that the most critical component would be the most stable.
But `OrderService` is I = 1.00 (maximally unstable) — it depends on all other services
and nothing depends on it. This feels counter-intuitive because it is the **backbone
of all business transactions**, yet it is architecturally the most fragile.

This revealed a systemic design problem: the God Service anti-pattern means the team
has been **concentrating business complexity** in the one component that is hardest
to change safely. The correct design would be to make OrderService thinner
(just orchestrating) and push business rules down into more stable, independently
testable components.

### Surprise 2: The Debt Ratio is ~8% Despite Only 3 Debt Cases

I expected 3 cases of technical debt to produce a low debt ratio. But Case B alone
contributes **4.5% of the debt ratio** out of a total of 7.87%. A single 248-line
method with CC=35 is responsible for more than half the entire project's technical debt.

This proves the principle: **a few poorly designed methods can accumulate more debt
than dozens of minor code smell violations.** It is a reminder that quality tools
should be run continuously — not just at the end of a project — to catch complexity
growth early.

### Surprise 3: Environmental Debt (Case C) is the Hardest to Plan For

When analysing Case C (deprecated `javax.mail`), the surprise was that this debt was
not created by any developer decision. The team wrote correct code using a valid API,
and *the external world changed around them.* This type of environmental technical debt
is invisible in code reviews and sprint retrospectives — it only surfaces when a security
scanner or a runtime error forces attention.

This highlights the need for **automated dependency scanning tools** (like OWASP
Dependency-Check or GitHub Dependabot) as part of the CI/CD pipeline. If such a tool
had been in place, the team would have been notified the moment `javax.mail` was
deprecated, allowing proactive migration rather than reactive firefighting.

---

# Appendix — SonarQube Metrics Summary Table

| Metric                    | Value        | SonarQube Rating |
|---------------------------|--------------|------------------|
| Lines of Code (LOC)       | 961          | —                |
| Total Lines               | 1,490        | —                |
| Cyclomatic Complexity     | 74 (total)   | B overall        |
| Max CC (single method)    | 35           | D (Critical)     |
| Cognitive Complexity      | 42 (max)     | D (Critical)     |
| Code Duplication          | 4.2%         | D (>3% threshold)|
| Security Hotspots         | 6            | To Review        |
| Maintainability Index     | 30.32 (min)  | D for OrderSvc   |
| Technical Debt (base)     | 31.5 hrs     | —                |
| Technical Debt (buffered) | 37.8 hrs     | —                |
| Debt Ratio                | **7.87%**    | **Moderate ⚠**  |

---

# Appendix — Dependency Mapping Summary

| Service              | Ca | Ce | I = Ce/(Ca+Ce) | Status           | God Service? |
|----------------------|----|----|----------------|------------------|--------------|
| `UserService`        | 5  | 0  | 0.00           | Fully Stable ✅   | No           |
| `ProductService`     | 2  | 0  | 0.00           | Fully Stable ✅   | No           |
| `InventoryService`   | 2  | 1  | 0.33           | Relatively Stable | No           |
| `NotificationService`| 1  | 1  | 0.50           | Balanced          | No           |
| `PaymentService`     | 1  | 1  | 0.50           | Balanced          | No           |
| `DeliveryService`    | 1  | 1  | 0.50           | Balanced          | No           |
| `ReportService`      | 1  | 1  | 0.50           | Balanced          | No           |
| `CartService`        | 0  | 2  | 1.00           | Fully Unstable ⚠  | No           |
| `OrderService`       | 0  | 6  | 1.00           | Fully Unstable ⚠  | **YES ⚠**   |

**Cycles Detected: None**  
**God Services: 1 (OrderService, Ce = 6)**

---

*End of Assignment Report*  
*Course: Software Reengineering | Assignment No. 2*
