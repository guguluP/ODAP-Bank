# ODAP Bank

Premium JavaFX 25 Desktop Banking Simulator with stunning theming (light/dark), interactive charts, CSV/PDF exports, bill pay, loans, and full admin panel.

## Features
- Secure demo auth (BCrypt) with CUSTOMER and ADMIN roles
- Beautiful split-screen login + runtime theme toggle (persisted)
- Full customer flows: Dashboard (charts), Accounts, Transfer, Bill Pay, Loans, History (exports), Profile
- Admin: customer mgmt, tx viewer, loan queue, system reports
- Ikonli icons + ControlsFX notifications + professional PDF statements

## Prerequisites
- JDK 25 (LTS)
- Maven 3.9+
- MySQL 8+ server running on localhost:3306

### Database (MySQL) Configuration
**Required:** Set the following environment variables before running:

```bash
export AETHERBANK_DB_URL="jdbc:mysql://127.0.0.1:3306/odap"
export AETHERBANK_DB_USER="your_mysql_user"
export AETHERBANK_DB_PASSWORD="your_secure_password"
```

On first launch, the database schema and demo data are automatically seeded. If connection fails, a clear error is printed with instructions.

## Run
**Important**: Start your MySQL server first (with the credentials above).

```bash
mvn clean javafx:run
```

For specific JDK:
```bash
JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-25.jdk/Contents/Home mvn clean javafx:run
```

## Demo Credentials (for local testing only)
| Role     | Username | Password |
|----------|----------|----------|
| Admin    | admin    | admin123 |
| Customer | @jdoe    | pass123  |
| Customer | @msmith  | pass123  |
| Customer | @rchen   | pass123  |

> **Note:** These credentials are auto-generated on first run. If you change the MySQL user/password, the demo accounts will still be created with these credentials.

## Architecture
Clean layered: model (JavaFX props) → dao (JDBC) → service (ACID) → controller (FXML)

## Theming
Click sun/moon in header. CSS in `src/main/resources/css/global.css` + view-specific. `.dark` class on root.

## Development
- Edit FXML/CSS → rerun
- Always `mvn clean` after pom/deps changes
- Tests: `mvn test` (most require live MySQL with seeded data; some are always-on)

Built following 2025-2026 best practices for beautiful JavaFX fintech UIs.

*Plan executed by Kilo - 2026-05-25*
