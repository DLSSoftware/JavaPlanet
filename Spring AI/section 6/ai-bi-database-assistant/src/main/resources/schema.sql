CREATE TABLE IF NOT EXISTS customers (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    email      VARCHAR(150),
    city       VARCHAR(80),
    country    VARCHAR(80),
    segment    VARCHAR(30),
    created_at DATE
);

CREATE TABLE IF NOT EXISTS products (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    name     VARCHAR(120) NOT NULL,
    category VARCHAR(40),
    price    DECIMAL(10,2) NOT NULL,
    stock    INT NOT NULL
);

CREATE TABLE IF NOT EXISTS orders (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    order_date  DATE NOT NULL,
    status      VARCHAR(20) NOT NULL,
    channel     VARCHAR(20),
    CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) REFERENCES customers(id)
);

CREATE TABLE IF NOT EXISTS order_items (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id   BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity   INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_items_order FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_items_product FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE IF NOT EXISTS query_log (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    question      VARCHAR(500),
    generated_sql TEXT,
    status        VARCHAR(20),
    row_count     INT,
    latency_ms    BIGINT,
    error_message VARCHAR(1000),
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
