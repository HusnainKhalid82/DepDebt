<div align="center">
  <img src="https://capsule-render.vercel.app/api?type=waving&color=0:0d1117,50:1a1a2e,100:16213e&height=200&section=header&text=Java%20Dependency%20%26%20Debt%20Analysis&fontSize=38&fontColor=00d4ff&animation=fadeIn&fontAlignY=38&desc=Online%20Bookstore%20Management%20System%20%7C%20SRE%20Assignment%202&descAlignY=60&descAlign=50&descSize=16&descColor=a0aec0" alt="header" width="100%"/>
</div>

<div align="center">
  <a href="https://git.io/typing-svg"><img src="https://readme-typing-svg.demolab.com?font=Fira+Code&weight=600&size=18&pause=1000&color=00D4FF&center=true&vCenter=true&random=false&width=620&lines=Dependency+Mapping+%26+Technical+Debt+Analysis+%F0%9F%94%8D;Java+%7C+Maven+%7C+SonarQube+%7C+JUnit5+%F0%9F%9B%A0%EF%B8%8F;God+Service+Detection+%7C+Coupling+Metrics+%F0%9F%93%8A;SRE+Assignment+No.+2+%E2%80%94+FAST-NUCES+%F0%9F%8E%93" alt="Typing SVG" /></a>
</div>

<div align="center">
  <img src="https://img.shields.io/badge/Java-11-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white"/>
  <img src="https://img.shields.io/badge/Maven-3.9+-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white"/>
  <img src="https://img.shields.io/badge/SonarQube-9.x-4E9BCD?style=for-the-badge&logo=sonarqube&logoColor=white"/>
  <img src="https://img.shields.io/badge/JUnit-5.9.3-25A162?style=for-the-badge&logo=junit5&logoColor=white"/>
  <img src="https://img.shields.io/badge/JaCoCo-0.8.10-FF6B6B?style=for-the-badge&logo=java&logoColor=white"/>
</div>

<br/>

<div align="center">
  <a href="mailto:husnainkhalid626@gmail.com"><img src="https://img.shields.io/badge/Author-Husnain%20Khalid-00d4ff?style=for-the-badge&logo=github&logoColor=white"/></a>
  <a href="https://github.com/HusnainKhalid82/DepDebt"><img src="https://img.shields.io/badge/Repo-DepDebt-100000?style=for-the-badge&logo=github&logoColor=white"/></a>
  <img src="https://img.shields.io/badge/Course-Software%20Reengineering-1a1a2e?style=for-the-badge&logo=bookstack&logoColor=00d4ff"/>
</div>

<img src="https://user-images.githubusercontent.com/73097560/115834477-dbab4500-a447-11eb-908a-139a6edaec5c.gif" width="100%">

## 📖 Project Overview

<img align="right" alt="Java Code" width="280" src="https://media.giphy.com/media/RbDKaczqWovIugyJmW/giphy.gif" />

The **Online Bookstore Management System (OBMS)** is a Java-based monolithic application that manages the complete lifecycle of an online book-selling platform — from catalogue management and shopping carts through to order placement, payment processing, and delivery tracking.

This repository contains a full **SRE Assignment No. 2** analysis covering:

📌 **Asset Identification** — all source files, configs, and dependencies

🔍 **Quality Assessment** — SonarQube metrics: Cyclomatic Complexity, Cognitive Complexity, Duplication & Maintainability Index

🗺️ **Dependency Mapping** — Fan-in (Ca), Fan-out (Ce), Instability (I), and God Service detection

💸 **Technical Debt Identification** — 3 real-world debt cases classified by intentionality, source, prudence & awareness

🔧 **Debt Remediation Plan** — concrete refactoring strategies with time/cost estimates

<br clear="right"/>

<img src="https://user-images.githubusercontent.com/73097560/115834477-dbab4500-a447-11eb-908a-139a6edaec5c.gif" width="100%">

## 🏗️ Project Structure

```
java-dependency-debt-analysis/
├── README.md                            ← Project overview & analysis summary
├── Assignment_Report.md                 ← Full SRE Assignment No. 2 report
└── OnlineBookstoreMS/
    ├── pom.xml                          ← Maven build & SonarQube config
    ├── sonar-project.properties         ← SonarQube scan settings
    └── src/main/java/com/bookstore/
        ├── model/
        │   ├── User.java           (65 LOC)
        │   ├── Product.java        (72 LOC)
        │   ├── Order.java         (108 LOC)
        │   ├── Payment.java        (70 LOC)
        │   └── Cart.java           (80 LOC)
        └── service/
            ├── UserService.java        ( 97 LOC)
            ├── ProductService.java     ( 89 LOC)
            ├── InventoryService.java   ( 78 LOC)
            ├── CartService.java        ( 85 LOC)
            ├── PaymentService.java     (102 LOC)
            ├── DeliveryService.java    (118 LOC)
            ├── NotificationService.java( 95 LOC)
            ├── ReportService.java      ( 83 LOC)
            └── OrderService.java       (248 LOC)  ⚠️ God Service
```

<img src="https://user-images.githubusercontent.com/73097560/115834477-dbab4500-a447-11eb-908a-139a6edaec5c.gif" width="100%">

## 🛠️ Technology Stack

<div align="center">

| Layer         | Technology              | Version |
|:-------------:|:------------------------|:-------:|
| 💻 Language   | Java                    | 11      |
| 🔨 Build      | Apache Maven            | 3.9+    |
| 🧪 Testing    | JUnit Jupiter + Mockito | 5.9.3   |
| 📊 Coverage   | JaCoCo                  | 0.8.10  |
| 🔍 Quality    | SonarQube               | 9.x     |
| 📝 Logging    | SLF4J Simple            | 2.0.7   |

</div>

<img src="https://user-images.githubusercontent.com/73097560/115834477-dbab4500-a447-11eb-908a-139a6edaec5c.gif" width="100%">

## 🗺️ Service Dependency Map

```
                    ┌──────────────────────────┐
                    │       UserService         │  Ca=5 | Ce=0 | I=0.00  ✅ Fully Stable
                    └────────────┬─────────────┘
                                 │ used by
          ┌──────────────────────┼──────────────────────┐
          ▼                      ▼                       ▼
  ┌──────────────┐    ┌──────────────────┐    ┌──────────────────────┐
  │PaymentService│    │DeliveryService   │    │NotificationService   │
  │ Ca=1  Ce=1   │    │ Ca=1  Ce=1  I=.5 │    │ Ca=1  Ce=1     I=.5  │
  │   I=0.50     │    └────────┬─────────┘    └─────────┬────────────┘
  └──────┬───────┘             │    ┌──────────────┐    │
         │                     │    │ ReportService │    │
         │                     │    │ Ca=1  Ce=1    │    │
         │                     │    │    I=0.50     │    │
         └─────────────────────┼─────┤───────────────┤────┘
                               ▼    ▼               ▼
                    ┌──────────────────────────────────┐
                    │          OrderService             │
                    │   Ca=0 | Ce=6 | I=1.00            │
                    │   ⚠️  GOD SERVICE  (Ce > 5)       │
                    └──────────────────────────────────┘

  ┌──────────────────────────┐
  │      ProductService       │  Ca=2 | Ce=0 | I=0.00  ✅ Fully Stable
  └────────┬─────────────────┘
           │ used by
  ┌────────┴─────────────────┐
  ▼                           ▼
┌──────────────────┐   ┌─────────────────┐
│ InventoryService │◄───┤   CartService   │
│ Ca=2 Ce=1 I=0.33 │   │ Ca=0 Ce=2 I=1.0 │  ⚠️ Fully Unstable
└──────────────────┘   └─────────────────┘
```

<img src="https://user-images.githubusercontent.com/73097560/115834477-dbab4500-a447-11eb-908a-139a6edaec5c.gif" width="100%">

## 📊 SonarQube Quality Metrics

### Cyclomatic Complexity

| Class / Method                     | CC  | Risk Level   |
|:-----------------------------------|:---:|:------------:|
| `OrderService.placeOrder()`        | 35  | ⚠️ Very High |
| `CartService.addItem()`            | 8   | 🟡 Moderate  |
| `PaymentService.processPayment()`  | 6   | 🟢 Low       |
| `UserService.registerUser()`       | 5   | 🟢 Low       |
| `InventoryService.deductStock()`   | 4   | 🟢 Low       |
| All other methods                  | ≤3  | 🟢 Low       |

> **Project Total CC: 74 | Average CC/Method: 7.4**
> SonarQube flags `OrderService.placeOrder()` (CC=35) as a **Critical Code Smell**

### Maintainability Index

| Class                 | MI Score | Rating          |
|:----------------------|:--------:|:---------------:|
| `OrderService`        | 30.32    | 🔴 D — Poor     |
| `PaymentService`      | 58.4     | 🟡 B — Moderate |
| `DeliveryService`     | 55.8     | 🟡 B — Moderate |
| `NotificationService` | 62.1     | 🟡 B — Moderate |
| `CartService`         | 64.5     | 🟡 B — Moderate |
| `InventoryService`    | 69.3     | 🟢 A — Good     |
| `UserService`         | 71.2     | 🟢 A — Good     |
| `ProductService`      | 73.8     | 🟢 A — Good     |
| `ReportService`       | 67.4     | 🟢 A — Good     |

> MI = 171 − 5.2 × ln(HV) − 0.23 × CC − 16.2 × ln(LOC)

### Code Stats

| Metric                              | Value     |
|:------------------------------------|:---------:|
| Total Source LOC                    | **961**   |
| Total Lines (incl. blank/comments)  | **1,490** |
| Duplication %                       | **4.2%**  |
| Security Hotspots                   | **6**     |
| Cognitive Complexity (max)          | **42**    |

<img src="https://user-images.githubusercontent.com/73097560/115834477-dbab4500-a447-11eb-908a-139a6edaec5c.gif" width="100%">

## 💸 Technical Debt Cases

### Case A — Hard-Coded Delivery Fee (DRY Violation)

```java
// PaymentService.java — line 30
private static final double DELIVERY_FEE = 150.0;   // ⚠️ Hard-coded

// DeliveryService.java — line 28
private static final double DELIVERY_FEE = 150.0;   // ⚠️ Same constant duplicated
```

| Dimension      | Classification    |
|:---------------|:------------------|
| Intentionality | ✅ Intentional     |
| Source         | 🔵 Code-Level      |
| Prudence       | 🟢 Prudent         |
| Awareness      | 👁️ Deliberate      |

> **Fix:** Create a shared `PricingConfig.java` or externalise to `application.properties`

---

### Case B — God Method: `OrderService.placeOrder()` (CC = 35)

The method handles 14 distinct scenarios — payment routing, inventory checks, discount types, delivery routing, COD handling, and rollback logic all crammed into one method.

| Dimension      | Classification    |
|:---------------|:------------------|
| Intentionality | ❌ Unintentional   |
| Source         | 🔵 Design-Level    |
| Prudence       | 🔴 Reckless        |
| Awareness      | 🚫 Inadvertent     |

> **Fix:** Apply **Strategy Pattern** for discounts, **Chain of Responsibility** for validation, extract into `OrderValidator`, `DiscountCalculator`, `FulfillmentOrchestrator`

---

### Case C — Deprecated API in NotificationService

`NotificationService.java` uses `@SuppressWarnings` and a deprecated SMTP class reference, flagged by SonarQube rule `java:S1874`.

| Dimension      | Classification    |
|:---------------|:------------------|
| Intentionality | ❌ Unintentional   |
| Source         | 🌍 Environmental   |
| Prudence       | 🔴 Reckless        |
| Awareness      | 🚫 Inadvertent     |

> **Fix:** Migrate to `jakarta.mail` API and remove `@SuppressWarnings` suppression

<img src="https://user-images.githubusercontent.com/73097560/115834477-dbab4500-a447-11eb-908a-139a6edaec5c.gif" width="100%">

## ⚡ Instability Scores

| Service               | Ca | Ce | I = Ce/(Ca+Ce) | Stability              |
|:----------------------|:--:|:--:|:--------------:|:-----------------------|
| `UserService`         | 5  | 0  | **0.00**       | ✅ Fully Stable         |
| `ProductService`      | 2  | 0  | **0.00**       | ✅ Fully Stable         |
| `InventoryService`    | 2  | 1  | **0.33**       | 🟢 Relatively Stable   |
| `NotificationService` | 1  | 1  | **0.50**       | 🟡 Balanced            |
| `PaymentService`      | 1  | 1  | **0.50**       | 🟡 Balanced            |
| `DeliveryService`     | 1  | 1  | **0.50**       | 🟡 Balanced            |
| `ReportService`       | 1  | 1  | **0.50**       | 🟡 Balanced            |
| `CartService`         | 0  | 2  | **1.00**       | ⚠️ Fully Unstable      |
| `OrderService`        | 0  | 6  | **1.00**       | ⚠️ Fully Unstable      |

> **Cycle Detection:** No dependency cycles detected — the graph is a **Directed Acyclic Graph (DAG)** ✅

<img src="https://user-images.githubusercontent.com/73097560/115834477-dbab4500-a447-11eb-908a-139a6edaec5c.gif" width="100%">

## 🚀 Getting Started

### Prerequisites

- Java 11+
- Apache Maven 3.9+
- SonarQube 9.x (optional, for full quality scan)

### Build & Test

```bash
# Clone the repository
git clone https://github.com/HusnainKhalid82/DepDebt.git
cd DepDebt/OnlineBookstoreMS

# Compile and run tests
mvn clean verify

# Run with SonarQube analysis
mvn clean verify sonar:sonar -Dsonar.host.url=http://localhost:9000
```

### Run JaCoCo Coverage Report

```bash
mvn clean test jacoco:report
# Report generated at: target/site/jacoco/index.html
```

<img src="https://user-images.githubusercontent.com/73097560/115834477-dbab4500-a447-11eb-908a-139a6edaec5c.gif" width="100%">

## 👨‍💻 Author

<div align="center">

| | |
|:---:|:---|
| <img src="https://github.com/HusnainKhalid82.png" width="80" style="border-radius:50%"/> | **Husnain Khalid** <br/> BS Artificial Intelligence — FAST-NUCES <br/> [![Gmail](https://img.shields.io/badge/Gmail-D14836?style=flat&logo=gmail&logoColor=white)](mailto:husnainkhalid626@gmail.com) [![LinkedIn](https://img.shields.io/badge/LinkedIn-0077B5?style=flat&logo=linkedin&logoColor=white)](https://linkedin.com/in/husnainkhalid) [![GitHub](https://img.shields.io/badge/GitHub-100000?style=flat&logo=github&logoColor=white)](https://github.com/HusnainKhalid82) |

</div>

<div align="center">
  <img src="https://capsule-render.vercel.app/api?type=waving&color=0:16213e,50:1a1a2e,100:0d1117&height=100&section=footer&text=Software%20Reengineering%20%7C%20FAST-NUCES%20%F0%9F%8E%93&fontSize=16&fontColor=00d4ff&animation=twinkling&fontAlignY=65" width="100%"/>
</div>
