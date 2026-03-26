CREATE TABLE IF NOT EXISTS categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(64) NOT NULL,
    parent_id BIGINT NULL,
    level INT NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    KEY idx_categories_parent_id (parent_id)
);

CREATE TABLE IF NOT EXISTS goods (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(128) NOT NULL,
    main_image VARCHAR(255) NOT NULL,
    gallery_images LONGTEXT NULL,
    description LONGTEXT NULL,
    sale_price DECIMAL(10,2) NOT NULL,
    market_price DECIMAL(10,2) NULL,
    stock INT NOT NULL,
    warning_stock INT NOT NULL DEFAULT 0,
    category_id BIGINT NOT NULL,
    attributes LONGTEXT NULL,
    tags VARCHAR(255) NULL,
    publish_time DATETIME NULL,
    status VARCHAR(32) NOT NULL,
    reject_reason VARCHAR(255) NULL,
    deleted TINYINT(1) NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    KEY idx_goods_category_id (category_id),
    KEY idx_goods_status (status),
    KEY idx_goods_created_at (created_at),
    KEY idx_goods_deleted_status (deleted, status)
);

CREATE TABLE IF NOT EXISTS buyers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(64) NOT NULL,
    phone VARCHAR(32) NOT NULL UNIQUE,
    total_order_count INT NOT NULL DEFAULT 0,
    total_order_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    last_order_time DATETIME NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    KEY idx_buyers_last_order_time (last_order_time),
    KEY idx_buyers_total_order_amount (total_order_amount)
);

CREATE TABLE IF NOT EXISTS orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(64) NOT NULL UNIQUE,
    buyer_id BIGINT NULL,
    buyer_name VARCHAR(64) NOT NULL,
    buyer_phone VARCHAR(32) NOT NULL,
    address VARCHAR(255) NOT NULL,
    items LONGTEXT NULL,
    goods_count INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_status VARCHAR(32) NOT NULL,
    delivery_status VARCHAR(32) NOT NULL,
    logistics_company VARCHAR(64) NULL,
    logistics_no VARCHAR(64) NULL,
    order_time DATETIME NULL,
    shipped_time DATETIME NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    KEY idx_orders_buyer_id (buyer_id),
    KEY idx_orders_order_time (order_time),
    KEY idx_orders_delivery_status (delivery_status),
    KEY idx_orders_payment_status (payment_status),
    CONSTRAINT fk_orders_buyer_id FOREIGN KEY (buyer_id) REFERENCES buyers (id)
);

CREATE TABLE IF NOT EXISTS order_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    goods_id BIGINT NULL,
    goods_name VARCHAR(128) NOT NULL,
    quantity INT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    line_amount DECIMAL(10,2) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    KEY idx_order_items_order_id (order_id),
    KEY idx_order_items_goods_id (goods_id),
    CONSTRAINT fk_order_items_order_id FOREIGN KEY (order_id) REFERENCES orders (id),
    CONSTRAINT fk_order_items_goods_id FOREIGN KEY (goods_id) REFERENCES goods (id)
);

CREATE TABLE IF NOT EXISTS sys_users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(64) NOT NULL UNIQUE,
    password VARCHAR(128) NOT NULL,
    real_name VARCHAR(64) NOT NULL,
    role VARCHAR(32) NOT NULL,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    KEY idx_sys_users_role_enabled (role, enabled)
);

CREATE TABLE IF NOT EXISTS operation_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(64) NOT NULL,
    operation_type VARCHAR(64) NOT NULL,
    action VARCHAR(255) NOT NULL,
    ip_address VARCHAR(255) NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    KEY idx_operation_logs_created_at (created_at),
    KEY idx_operation_logs_username (username)
);

CREATE TABLE IF NOT EXISTS system_configs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(64) NOT NULL UNIQUE,
    config_value VARCHAR(512) NOT NULL,
    description VARCHAR(255) NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);
