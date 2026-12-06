CREATE TABLE customer_orders (
    id BIGINT NOT NULL AUTO_INCREMENT,
    customer_name VARCHAR(150) NOT NULL,
    product_code VARCHAR(50) NOT NULL,
    quantity INT NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_order_quantity CHECK (quantity > 0)
);
