
-- =====================================================
-- SISTEMA DE GESTION COMERCIAL E INVENTARIO
-- MySQL 8.x
-- Motor: InnoDB
-- Charset: utf8mb4
-- =====================================================

CREATE DATABASE IF NOT EXISTS sisgestion
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE sisgestion;

-- =====================================================
-- 1. ROLES
-- =====================================================

CREATE TABLE roles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30) NOT NULL UNIQUE,
    description VARCHAR(150)
) ENGINE=InnoDB;

-- =====================================================
-- 2. USERS
-- =====================================================

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(60) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_users_role
        FOREIGN KEY (role_id)
        REFERENCES roles(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    INDEX idx_users_role (role_id),
    INDEX idx_users_active (active)
) ENGINE=InnoDB;

-- =====================================================
-- 3. CATEGORIES
-- =====================================================

CREATE TABLE categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- =====================================================
-- 4. TAX RATES
-- Alícuotas de IVA configurables
-- =====================================================

CREATE TABLE tax_rates (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    rate DECIMAL(5,2) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT chk_tax_rate
        CHECK (rate >= 0 AND rate <= 100)
) ENGINE=InnoDB;

-- =====================================================
-- 5. PRODUCTS
-- sale_price_net = precio sin IVA
-- =====================================================

CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    supplier_id BIGINT NOT NULL,
    category_id INT NOT NULL,
    tax_rate_id INT NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    description VARCHAR(255),
    sale_price_net DECIMAL(15,2) NOT NULL,
    min_stock DECIMAL(15,3) NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_products_category
        FOREIGN KEY (category_id)
        REFERENCES categories(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_products_tax_rate
        FOREIGN KEY (tax_rate_id)
        REFERENCES tax_rates(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT chk_product_sale_price
        CHECK (sale_price_net >= 0),

    CONSTRAINT chk_product_min_stock
        CHECK (min_stock >= 0),

    INDEX idx_products_name (name),
    INDEX idx_products_category (category_id),
    INDEX idx_products_active (active)
) ENGINE=InnoDB;

-- =====================================================
-- 6. SUPPLIERS
-- =====================================================

CREATE TABLE suppliers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    business_name VARCHAR(150) NOT NULL,
    tax_id VARCHAR(20) UNIQUE,
    email VARCHAR(150),
    phone VARCHAR(30),
    address VARCHAR(255),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_suppliers_name (business_name),
    INDEX idx_suppliers_active (active)
) ENGINE=InnoDB;

ALTER TABLE products
    ADD CONSTRAINT fk_products_supplier
        FOREIGN KEY (supplier_id)
        REFERENCES suppliers(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    ADD INDEX idx_products_supplier (supplier_id);

-- =====================================================
-- 7. PRODUCT BARCODES
-- =====================================================

CREATE TABLE bar_codes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(64) NOT NULL UNIQUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE product_barcodes (
    product_id BIGINT NOT NULL,
    bar_code_id BIGINT NOT NULL,

    PRIMARY KEY (product_id, bar_code_id),
    UNIQUE KEY uk_product_barcodes_bar_code (bar_code_id),

    CONSTRAINT fk_product_barcodes_product
        FOREIGN KEY (product_id)
        REFERENCES products(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_product_barcodes_bar_code
        FOREIGN KEY (bar_code_id)
        REFERENCES bar_codes(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- =====================================================
-- 8. PURCHASES
-- Comprobante del proveedor
-- =====================================================

CREATE TABLE purchases (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    supplier_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,

    document_type VARCHAR(30),
    point_of_sale VARCHAR(5),
    document_number VARCHAR(20),

    purchase_date DATETIME NOT NULL,
    net_subtotal DECIMAL(15,2) NOT NULL DEFAULT 0,
    tax_total DECIMAL(15,2) NOT NULL DEFAULT 0,
    total DECIMAL(15,2) NOT NULL DEFAULT 0,

    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    notes VARCHAR(500),

    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_purchases_supplier
        FOREIGN KEY (supplier_id)
        REFERENCES suppliers(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_purchases_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT chk_purchase_status
        CHECK (status IN ('DRAFT', 'RECEIVED', 'CANCELLED')),

    CONSTRAINT chk_purchase_totals
        CHECK (
            net_subtotal >= 0
            AND tax_total >= 0
            AND total >= 0
        ),

    CONSTRAINT chk_purchase_document
        CHECK (
            status = 'DRAFT'
            OR (
                document_type IS NOT NULL
                AND point_of_sale IS NOT NULL
                AND document_number IS NOT NULL
            )
        ),

    UNIQUE KEY uk_purchase_document (
        supplier_id,
        document_type,
        point_of_sale,
        document_number
    ),

    INDEX idx_purchases_date (purchase_date),
    INDEX idx_purchases_status (status),
    INDEX idx_purchases_supplier (supplier_id)
) ENGINE=InnoDB;

-- =====================================================
-- 9. PURCHASE DETAILS
-- unit_cost_net = costo unitario sin IVA
-- tax_rate = alicuota historica aplicada
-- =====================================================

CREATE TABLE purchase_details (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    purchase_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    tax_rate_id INT NOT NULL,

    quantity DECIMAL(15,3) NOT NULL,
    unit_cost_net DECIMAL(15,2) NOT NULL,
    tax_rate DECIMAL(5,2) NOT NULL,
    subtotal_net DECIMAL(15,2) NOT NULL,
    tax_amount DECIMAL(15,2) NOT NULL,
    total DECIMAL(15,2) NOT NULL,

    CONSTRAINT fk_purchase_details_purchase
        FOREIGN KEY (purchase_id)
        REFERENCES purchases(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_purchase_details_product
        FOREIGN KEY (product_id)
        REFERENCES products(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_purchase_details_tax
        FOREIGN KEY (tax_rate_id)
        REFERENCES tax_rates(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT chk_purchase_detail_quantity
        CHECK (quantity > 0),

    CONSTRAINT chk_purchase_detail_cost
        CHECK (unit_cost_net >= 0),

    CONSTRAINT chk_purchase_detail_tax
        CHECK (tax_rate >= 0 AND tax_rate <= 100),

    CONSTRAINT chk_purchase_detail_totals
        CHECK (
            subtotal_net >= 0
            AND tax_amount >= 0
            AND total >= 0
        ),

    INDEX idx_purchase_details_purchase (purchase_id),
    INDEX idx_purchase_details_product (product_id)
) ENGINE=InnoDB;

-- =====================================================
-- 10. SALES
-- =====================================================

CREATE TABLE sales (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,

    sale_date DATETIME NOT NULL,
    net_subtotal DECIMAL(15,2) NOT NULL DEFAULT 0,
    tax_total DECIMAL(15,2) NOT NULL DEFAULT 0,
    total DECIMAL(15,2) NOT NULL DEFAULT 0,

    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    notes VARCHAR(500),

    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_sales_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT chk_sale_status
        CHECK (status IN ('DRAFT', 'CONFIRMED', 'CANCELLED')),

    CONSTRAINT chk_sale_totals
        CHECK (
            net_subtotal >= 0
            AND tax_total >= 0
            AND total >= 0
        ),

    INDEX idx_sales_date (sale_date),
    INDEX idx_sales_status (status),
    INDEX idx_sales_user (user_id)
) ENGINE=InnoDB;

-- =====================================================
-- 11. SALE DETAILS
-- unit_price_net = precio unitario sin IVA
-- =====================================================

CREATE TABLE sale_details (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sale_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    tax_rate_id INT NOT NULL,

    quantity DECIMAL(15,3) NOT NULL,
    unit_price_net DECIMAL(15,2) NOT NULL,
    tax_rate DECIMAL(5,2) NOT NULL,
    subtotal_net DECIMAL(15,2) NOT NULL,
    tax_amount DECIMAL(15,2) NOT NULL,
    total DECIMAL(15,2) NOT NULL,

    CONSTRAINT fk_sale_details_sale
        FOREIGN KEY (sale_id)
        REFERENCES sales(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_sale_details_product
        FOREIGN KEY (product_id)
        REFERENCES products(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_sale_details_tax
        FOREIGN KEY (tax_rate_id)
        REFERENCES tax_rates(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT chk_sale_detail_quantity
        CHECK (quantity > 0),

    CONSTRAINT chk_sale_detail_price
        CHECK (unit_price_net >= 0),

    CONSTRAINT chk_sale_detail_tax
        CHECK (tax_rate >= 0 AND tax_rate <= 100),

    CONSTRAINT chk_sale_detail_totals
        CHECK (
            subtotal_net >= 0
            AND tax_amount >= 0
            AND total >= 0
        ),

    INDEX idx_sale_details_sale (sale_id),
    INDEX idx_sale_details_product (product_id)
) ENGINE=InnoDB;

-- =====================================================
-- 12. PAYMENT METHODS
-- =====================================================

CREATE TABLE payment_methods (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(80) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

-- =====================================================
-- 13. SALE PAYMENTS
-- Una venta puede tener varios medios de pago
-- =====================================================

CREATE TABLE sale_payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sale_id BIGINT NOT NULL,
    payment_method_id INT NOT NULL,

    amount DECIMAL(15,2) NOT NULL,
    reference VARCHAR(100),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_sale_payments_sale
        FOREIGN KEY (sale_id)
        REFERENCES sales(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_sale_payments_method
        FOREIGN KEY (payment_method_id)
        REFERENCES payment_methods(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT chk_sale_payment_amount
        CHECK (amount > 0),

    INDEX idx_sale_payments_sale (sale_id),
    INDEX idx_sale_payments_method (payment_method_id)
) ENGINE=InnoDB;

-- =====================================================
-- 14. INVENTORY
-- average_cost_net = costo promedio ponderado sin IVA
-- =====================================================

CREATE TABLE inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL UNIQUE,

    stock DECIMAL(15,3) NOT NULL DEFAULT 0,
    average_cost_net DECIMAL(15,2) NOT NULL DEFAULT 0,

    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_inventory_product
        FOREIGN KEY (product_id)
        REFERENCES products(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT chk_inventory_stock
        CHECK (stock >= 0),

    CONSTRAINT chk_inventory_average_cost
        CHECK (average_cost_net >= 0)
) ENGINE=InnoDB;

-- =====================================================
-- 15. STOCK ADJUSTMENTS
-- =====================================================

CREATE TABLE stock_adjustments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,

    reason VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',

    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_stock_adjustments_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT chk_stock_adjustment_status
        CHECK (status IN ('DRAFT', 'CONFIRMED', 'CANCELLED')),

    INDEX idx_stock_adjustments_date (created_at),
    INDEX idx_stock_adjustments_status (status)
) ENGINE=InnoDB;

-- =====================================================
-- 16. STOCK ADJUSTMENT DETAILS
-- =====================================================

CREATE TABLE stock_adjustment_details (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    adjustment_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,

    direction VARCHAR(10) NOT NULL,
    quantity DECIMAL(15,3) NOT NULL,

    CONSTRAINT fk_adjustment_details_adjustment
        FOREIGN KEY (adjustment_id)
        REFERENCES stock_adjustments(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_adjustment_details_product
        FOREIGN KEY (product_id)
        REFERENCES products(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT chk_adjustment_direction
        CHECK (direction IN ('INCREASE', 'DECREASE')),

    CONSTRAINT chk_adjustment_quantity
        CHECK (quantity > 0),

    INDEX idx_adjustment_details_adjustment (adjustment_id),
    INDEX idx_adjustment_details_product (product_id)
) ENGINE=InnoDB;

-- =====================================================
-- 17. STOCK MOVEMENTS
-- Cada movimiento tiene un unico origen:
-- compra, venta o ajuste.
-- quantity siempre es positiva.
-- =====================================================

CREATE TABLE stock_movements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    product_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,

    purchase_detail_id BIGINT,
    sale_detail_id BIGINT,
    adjustment_detail_id BIGINT,

    type VARCHAR(30) NOT NULL,
    quantity DECIMAL(15,3) NOT NULL,

    stock_before DECIMAL(15,3) NOT NULL,
    stock_after DECIMAL(15,3) NOT NULL,

    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_stock_movements_product
        FOREIGN KEY (product_id)
        REFERENCES products(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_stock_movements_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_stock_movements_purchase_detail
        FOREIGN KEY (purchase_detail_id)
        REFERENCES purchase_details(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_stock_movements_sale_detail
        FOREIGN KEY (sale_detail_id)
        REFERENCES sale_details(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_stock_movements_adjustment_detail
        FOREIGN KEY (adjustment_detail_id)
        REFERENCES stock_adjustment_details(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT chk_stock_movement_type
        CHECK (
            type IN (
                'PURCHASE_IN',
                'SALE_OUT',
                'ADJUSTMENT_IN',
                'ADJUSTMENT_OUT',
                'SALE_REVERSAL',
                'PURCHASE_REVERSAL'
            )
        ),

    CONSTRAINT chk_stock_movement_quantity
        CHECK (quantity > 0),

    CONSTRAINT chk_stock_movement_stock
        CHECK (stock_before >= 0 AND stock_after >= 0),

    INDEX idx_stock_movements_product_date (
        product_id,
        created_at
    ),

    INDEX idx_stock_movements_user (user_id),
    INDEX idx_stock_movements_type (type)
) ENGINE=InnoDB;

-- =====================================================
-- FIN DEL ESQUEMA
-- =====================================================
