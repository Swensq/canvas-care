-- Canvas & Care - database schema

CREATE DATABASE IF NOT EXISTS canvascare
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE canvascare;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS audit_log;
DROP TABLE IF EXISTS sales_report_lines;
DROP TABLE IF EXISTS sales_reports;
DROP TABLE IF EXISTS alerts;
DROP TABLE IF EXISTS amazon_stock;
DROP TABLE IF EXISTS prep_stock;
DROP TABLE IF EXISTS receipts;
DROP TABLE IF EXISTS order_lines;
DROP TABLE IF EXISTS purchase_orders;
DROP TABLE IF EXISTS product_certifications;
DROP TABLE IF EXISTS certifications;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;

SET FOREIGN_KEY_CHECKS = 1;

-- users
CREATE TABLE users (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    username        VARCHAR(50)  NOT NULL UNIQUE,
    email           VARCHAR(100) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    role            ENUM('ADMIN','OPERATOR','AUDITOR') NOT NULL,
    active          BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- categories
CREATE TABLE categories (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(80) NOT NULL UNIQUE,
    description  VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- products
CREATE TABLE products (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    sku           VARCHAR(50)  NOT NULL UNIQUE,
    name          VARCHAR(120) NOT NULL,
    asin_amazon   VARCHAR(20),
    category_id   INT,
    min_stock     INT NOT NULL DEFAULT 0,
    critical      BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- certifications: required certificates for some products
CREATE TABLE certifications (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    name              VARCHAR(80) NOT NULL,
    issuing_authority VARCHAR(120),
    valid_from        DATE,
    valid_to          DATE,
    restriction_type  ENUM('BLOCK','WARNING') NOT NULL DEFAULT 'WARNING'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- product to certification (M:N)
CREATE TABLE product_certifications (
    product_id        INT NOT NULL,
    certification_id  INT NOT NULL,
    PRIMARY KEY (product_id, certification_id),
    FOREIGN KEY (product_id)        REFERENCES products(id)        ON DELETE CASCADE,
    FOREIGN KEY (certification_id)  REFERENCES certifications(id)  ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- purchase_orders
CREATE TABLE purchase_orders (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    supplier       VARCHAR(120) NOT NULL,
    order_date     DATE NOT NULL,
    expected_date  DATE,
    status         ENUM('CREATED','SHIPPED','RECEIVED','CLOSED') NOT NULL DEFAULT 'CREATED'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- order lines
CREATE TABLE order_lines (
    id                 INT AUTO_INCREMENT PRIMARY KEY,
    purchase_order_id  INT NOT NULL,
    product_id         INT NOT NULL,
    ordered_qty        INT NOT NULL,
    shipped_qty        INT NOT NULL DEFAULT 0,
    received_qty       INT NOT NULL DEFAULT 0,
    FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id)        REFERENCES products(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- receipts
CREATE TABLE receipts (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    order_line_id  INT NOT NULL,
    user_id        INT,
    receipt_date   DATE NOT NULL,
    qty            INT NOT NULL,
    FOREIGN KEY (order_line_id) REFERENCES order_lines(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id)       REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- stock by location
CREATE TABLE prep_stock (
    product_id    INT PRIMARY KEY,
    quantity      INT NOT NULL DEFAULT 0,
    last_updated  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE amazon_stock (
    product_id    INT PRIMARY KEY,
    fba_qty       INT NOT NULL DEFAULT 0,
    fbm_qty       INT NOT NULL DEFAULT 0,
    last_updated  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- alerts: replenishment notifications
CREATE TABLE alerts (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    product_id          INT NOT NULL,
    alert_date          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reason              VARCHAR(60) NOT NULL,
    consolidated_stock  INT NOT NULL,
    addressed           BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- sales reports
CREATE TABLE sales_reports (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    user_id       INT,
    period_from   DATE NOT NULL,
    period_to     DATE NOT NULL,
    channel       VARCHAR(30),
    generated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE sales_report_lines (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    sales_report_id   INT NOT NULL,
    product_id        INT NOT NULL,
    sold_qty          INT NOT NULL,
    revenue           DECIMAL(12,2) NOT NULL,
    currency          VARCHAR(8) NOT NULL DEFAULT 'USD',
    returns           INT NOT NULL DEFAULT 0,
    FOREIGN KEY (sales_report_id) REFERENCES sales_reports(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id)      REFERENCES products(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- audit_log: trace of important actions
CREATE TABLE audit_log (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    user_id   INT,
    log_date  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    entity    VARCHAR(40) NOT NULL,
    action    VARCHAR(20) NOT NULL,
    details   VARCHAR(255),
    FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
