# Canvas & Care

Java + JDBC + MySQL inventory management with Swing GUI.
Built with the DAO design pattern.

## Project structure

```
canvas-care/
├── db/
│   ├── 01_create_tables.sql
│   └── 02_seed_data.sql
├── diagramas/
├── src/main/java/
│   ├── Main.java
│   ├── model/      entities
│   ├── dao/        DAO interfaces and implementations
│   ├── db/         DatabaseConfig, DatabaseConnection
│   ├── service/    business logic + password hashing
│   └── ui/         Swing windows
├── pom.xml
└── README.md
```

## Requirements

- Java 17
- Maven 3.9
- MySQL 8.0
- phpMyAdmin

## Setting up MySQL

### 1) Start MySQL server

| Setting       | Value             |
|---------------|-------------------|
| Host          | 127.0.0.1         |
| Port          | 3306 (or 8889)    |
| Root user     | root              |
| Root password | root              |

### 2) Load the schema and data

In phpMyAdmin click the SQL tab, paste the content of
`db/01_create_tables.sql` and run it. Then do the same with
`db/02_seed_data.sql`.

Or from the command line:

```bash
export PATH="/Applications/MAMP/Library/bin:$PATH"
mysql -u root -proot -h 127.0.0.1 -P 3306 < db/01_create_tables.sql
mysql -u root -proot -h 127.0.0.1 -P 3306 < db/02_seed_data.sql
```

## Building and running

```bash
mvn clean package
java -jar target/canvas-care.jar
```

The entry point is the class `Main` (default package).

A login window opens. Test users:

| Username  | Password   | Role     |
|-----------|------------|----------|
| admin     | admin123   | ADMIN    |
| operator  | op123      | OPERATOR |
| auditor   | audit123   | AUDITOR  |

## Roles

- ADMIN: everything, including user management.
- OPERATOR: products, categories, purchase orders, stock, alerts.
- AUDITOR: read-only access.

## How the DAO pattern is applied

Each entity has a DAO interface in `dao/` (e.g. `UserDAO`) and a JDBC
implementation `UserDAOImpl`. The DAOs expose:

- `findAll()`
- `findById(int id)`
- `create(...)`
- `update(...)`
- `delete(int id)`

SQL lives only inside the `*DAOImpl` classes. The Swing windows do not
contain SQL: they call services (`service/`), and services call DAOs.

## Testing CRUD

Log in as `admin`:

- Products → New / Edit / Delete / Refresh. The JTable refreshes after
  each operation.
- Categories → same.
- Purchase orders → New (supplier + first line), Details, Delete.
- Stock → Show consolidated quantity, Update PREP, Update Amazon.
- Alerts → Evaluate now, Mark addressed.
- Users (admin only) → New / Edit / Delete.

To verify in phpMyAdmin, open the `canvascare` database and browse the
table that was changed.

## Database schema

`db/01_create_tables.sql` creates 14 tables in the `canvascare` database
(InnoDB / utf8mb4):

`users`, `categories`, `products`, `certifications`,
`product_certifications`, `purchase_orders`, `order_lines`, `receipts`,
`prep_stock`, `amazon_stock`, `alerts`, `sales_reports`,
`sales_report_lines`, `audit_log`.

The script drops the tables before creating them, so it can be re-run.
