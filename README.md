<div align="center">

# ODAP Bank

**A JavaFX desktop banking simulator with a layered architecture, ACID-safe transfers, and a full admin console.**

[![Java](https://img.shields.io/badge/Java-25%20LTS-orange)](#prerequisites)
[![JavaFX](https://img.shields.io/badge/JavaFX-25-blue)](#prerequisites)
[![MySQL](https://img.shields.io/badge/MySQL-8%2B-4479A1)](#database-setup)
[![Build](https://img.shields.io/badge/Build-Maven-C71A36)](#running-the-application)
[![Tests](https://img.shields.io/badge/Tests-JUnit%205-25A162)](#testing)

</div>

---

## ⚠️ Before You Clone: Credential Notice

This repository's tracked `src/main/resources/application.properties` currently ships with a hardcoded MySQL username and password as a development default. `.gitignore` lists this path for *future* commits, but the file is already present in repo history.

**If you fork or build on this project:**
1. Treat that password as compromised — do not reuse it anywhere.
2. Run `git rm --cached src/main/resources/application.properties` and rotate the credential.
3. Use `application.properties.example` as your template and supply real values only via environment variables (below) or an untracked local file.

This is a portfolio/demo project; please don't deploy it as-is against a production database.

---

## Overview

ODAP Bank is a desktop banking simulator built with **JavaFX 25** on top of a **MySQL** backend, modeling the core flows of a retail bank: checking/savings accounts, peer-to-peer transfers by payee handle, bill pay, loan origination with amortized payments, transaction history with CSV/PDF export, and a separate admin console for account, transaction, and loan oversight.

It's structured as a real layered application rather than a single-file demo — DAOs for persistence, transactional services for business rules, and FXML controllers for the UI — and includes its own login rate-limiting, connection pooling, and self-seeding demo database.

## Features

### Customer
- **Dashboard** — balance summary and spending breakdown via interactive charts
- **Accounts** — view and open CHECKING / SAVINGS accounts
- **Transfer** — send money to another user by **payee handle** (`@username`) or raw account number, with self-transfer and insufficient-funds checks
- **Bill Pay** — categorized one-off payments (Utilities, Entertainment, etc.)
- **Loans** — apply for a loan; monthly payment is computed with the standard amortization formula, not a flat estimate
- **History** — full transaction history, exportable to **CSV** and to a formatted **PDF statement** (via Apache PDFBox)
- **Profile** — update personal details, change password

### Admin
- Customer management across all users and accounts
- Global transaction viewer
- Loan approval queue, with a server-side check that the disbursement account actually belongs to the applicant before funds move
- System-level reporting

### Platform
- BCrypt password hashing (`jBCrypt`)
- Login lockout after 5 failed attempts (15-minute cooldown), enforced server-side in `ErrorHandler`
- Multi-step transfers and loan disbursement run inside explicit JDBC transactions with rollback on failure — balances and their corresponding transaction records are never written independently
- HikariCP connection pooling
- Indian Rupee (₹) currency formatting throughout
- Self-bootstrapping schema: on first connection, the app creates tables, applies a legacy-column migration if needed, and seeds demo accounts/transactions automatically
- Light/dark theming, toggled at runtime and persisted, built on Ikonli icon packs and ControlsFX notifications

## Tech Stack

| Layer | Technology |
|---|---|
| UI | JavaFX 25 (FXML + CSS), Ikonli, ControlsFX |
| Language | Java 25 (LTS) |
| Persistence | MySQL 8+, JDBC, HikariCP |
| Security | jBCrypt |
| Reporting | Apache PDFBox (PDF), custom CSV exporter |
| Logging | SLF4J + Logback |
| Testing | JUnit 5, H2 (in-memory), Testcontainers (MySQL) |
| Build | Maven, `javafx-maven-plugin` |

## Architecture

```
controller (FXML)  →  service (business rules, transactions)  →  dao (JDBC)  →  MySQL
       ↑                                                              ↑
     model (JavaFX-bound POJOs, shared by all layers) ────────────────┘
```

- **`model`** — `User`, `Account`, `Transaction`, `Loan`: plain data carriers used across all layers.
- **`dao`** — One DAO per entity (`UserDAO`, `AccountDAO`, `TransactionDAO`, `LoanDAO`); raw JDBC against the connection pool, no business logic.
- **`service`** — Where the rules live:
  - `AuthService` — login, registration (with auto-generated unique `@payee` handles and default starter accounts, created atomically), password changes
  - `BankingService` — transfers, deposits, withdrawals, bill pay, account/loan administration; every multi-row mutation is wrapped in a transaction with rollback
  - `LoanService` — amortized monthly payment calculation, application, approval delegation
  - `ReportService` — assembles a user's transaction history and hands it to the CSV/PDF exporters
- **`controller`** — One controller per FXML view, plus an `admin/` subpackage for the admin-only screens, wired together by `MainShellController`.
- **`util`** — `DBManager` (pool + bootstrap), `ThemeManager`, `SessionManager`, `ErrorHandler` (login lockout), `CSVExporter`, `PDFExporter`, `ValidationUtil`, `CurrencyUtil`, `ServiceFactory`, `AnimationUtils`.

## Project Structure

```
ODAP-Bank/
├── pom.xml
├── dependency-tree.txt
├── src/
│   ├── main/
│   │   ├── java/com/odap/
│   │   │   ├── OdapBankApp.java        # Entry point — launches LoginView.fxml
│   │   │   ├── controller/             # One controller per screen
│   │   │   │   └── admin/              # Admin-only screens
│   │   │   ├── dao/                    # JDBC data access
│   │   │   ├── model/                  # JavaFX-bound domain objects
│   │   │   ├── service/                # Business logic + transaction boundaries
│   │   │   └── util/                   # DB pooling, theming, sessions, exporters, validation
│   │   └── resources/
│   │       ├── fxml/                   # One FXML file per controller
│   │       ├── css/                    # global.css + per-view stylesheets
│   │       ├── application.properties          # ⚠ tracked — see credential notice above
│   │       ├── application.properties.example  # safe template
│   │       └── db/
│   │           ├── schema.sql          # Table + index definitions
│   │           └── migration/          # Legacy schema migrations (auto-applied at boot)
│   └── test/
│       └── java/com/odap/service/BankingServiceTest.java
└── README.md
```

## Prerequisites

- **JDK 25** (LTS)
- **Maven 3.9+**
- **MySQL 8+**, reachable at `localhost:3306` (or update the JDBC URL below)

## Database Setup

ODAP Bank reads its connection details from, in order of precedence: JVM system properties → environment variables → `application.properties`. **Environment variables are the recommended path:**

```bash
export AETHERBANK_DB_URL="jdbc:mysql://127.0.0.1:3306/odap"
export AETHERBANK_DB_USER="your_mysql_user"
export AETHERBANK_DB_PASSWORD="your_secure_password"
```

> The `AETHERBANK_` prefix is a holdover from an earlier project name; it configures the `odap` schema, not a separate service.

On the first successful connection, `DBManager`:
1. Checks whether `users` already has data — if so, skips setup entirely.
2. Detects and auto-migrates a legacy `transactions.timestamp` column to `created_at`, if present.
3. Executes `db/schema.sql` to create all tables and indexes.
4. Seeds one admin and three demo customers with realistic transaction history (see below).

If the connection fails, a descriptive error is logged and surfaced in the UI rather than failing silently.

## Running the Application

Start MySQL first, then:

```bash
mvn clean javafx:run
```

To target a specific JDK install explicitly:

```bash
JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-25.jdk/Contents/Home mvn clean javafx:run
```

## Demo Credentials

Seeded automatically on first run, independent of which MySQL user/password you configure:

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Customer | `@jdoe` | `pass123` |
| Customer | `@msmith` | `pass123` |
| Customer | `@rchen` | `pass123` |

Each seeded customer has a CHECKING and SAVINGS account starting at ₹1,000, plus roughly 14 historical transactions spread over 8 months across deposits, withdrawals, transfers, and bill payments, generated with a fixed random seed for reproducibility. For local testing only — change these before exposing the app beyond your machine.

## Theming

Toggle light/dark mode via the sun/moon icon in the header; the choice persists across sessions. Shared design tokens live in `src/main/resources/css/global.css`; each view layers its own stylesheet on top. Dark mode is applied via a `.dark` class on the scene root.

## Testing

```bash
mvn test
```

`BankingServiceTest` covers currency formatting, the loan amortization formula, and login lockout behavior (lock after 5 failures, reset on success). Most service-level tests assume a live, seeded MySQL instance; H2 and Testcontainers are available as test-scope dependencies for running parts of the suite in isolation.

## Development Notes

- FXML/CSS changes don't require a rebuild — just rerun.
- Run `mvn clean` after any `pom.xml` or dependency change.
- New entities should follow the existing four-layer pattern (`model` → `dao` → `service` → `controller`) rather than querying the database directly from a controller.

## License

No license file is currently included in this repository. All rights reserved by the author unless a license is added.

---

<div align="center">
<sub>Built as a demonstration of layered JavaFX desktop architecture and transactional banking logic.</sub>
</div>
