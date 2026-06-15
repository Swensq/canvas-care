# Canvas & Care

Java + JDBC + MySQL application for inventory management of Amazon
supplements with GUI.

## Project structure

```
canvas-care/
├── db/
│   ├── 01_create_tables.sql
│   └── 02_seed_data.sql
├── diagramas/
├── src/
│   ├── BLL/    entities, services, password hashing
│   ├── DLL/    JDBC connection, repositories
│   └── GUI/    Main, Swing frames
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

| Setting       | Value                   |
|---------------|-------------------------|
| Host          | 127.0.0.1               |
| Port          | 3306 (or 8889)          |
| Root user     | root                    |
| Root password | root                    |

### 2) Open phpMyAdmin or CLI

In phpMyAdmin:
1. Click the SQL tab.
2. Open `db/01_create_tables.sql`, copy all its content, paste it in the
   SQL field and click Go.
3. Repeat with `db/02_seed_data.sql`.

Or via the command line:

```bash
export PATH="/Applications/MAMP/Library/bin:$PATH"
mysql -u root -proot -h 127.0.0.1 -P 3306 < db/01_create_tables.sql
mysql -u root -proot -h 127.0.0.1 -P 3306 < db/02_seed_data.sql
```

## Building and running

### Build

```bash
mvn clean package
```

This produces `target/canvas-care.jar`.

### Run the GUI

```bash
java -jar target/canvas-care.jar
```

A login window opens. Use one of the test users:

| Username  | Password   | Role     |
|-----------|------------|----------|
| admin     | admin123   | ADMIN    |
| operator  | op123      | OPERATOR |
| auditor   | audit123   | AUDITOR  |

### Change the database settings

```bash
DB_HOST=127.0.0.1 \
DB_PORT=8889 \
DB_NAME=canvascare \
DB_USER=root \
DB_PASSWORD=root \
java -jar target/canvas-care.jar
```

Defaults:

| Variable      | Default            |
|---------------|--------------------|
| DB_HOST       | localhost          |
| DB_PORT       | 3306               |
| DB_NAME       | canvascare         |
| DB_USER       | root               |
| DB_PASSWORD   | root               |

## Testing CRUD

Log in as `admin`:

- Products: New, Edit, Delete, Refresh.
- Categories: New, Edit, Delete, Refresh.
- Purchase orders: New (supplier + first line), Details, Delete.
- Stock: Show consolidated stock, Update PREP, Update Amazon.
- Alerts: Evaluate now, Mark addressed.
- Users (admin only): New, Edit, Delete.

To verify in phpMyAdmin: open the `canvascare` database and browse the
table that was changed.

## Roles

- ADMIN: everything, including user management.
- OPERATOR: products, categories, purchase orders, stock, alerts.
- AUDITOR: read-only access.

## Database schema

`db/01_create_tables.sql` creates 14 tables in the `canvascare` database
(InnoDB / utf8mb4):

`users`, `categories`, `products`, `certifications`,
`product_certifications`, `purchase_orders`, `order_lines`, `receipts`,
`prep_stock`, `amazon_stock`, `alerts`, `sales_reports`,
`sales_report_lines`, `audit_log`.

The script drops the tables before creating them, so it can be re-run.
