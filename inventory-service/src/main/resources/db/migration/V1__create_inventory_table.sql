CREATE TABLE inventory (
    id BIGINT NOT NULL AUTO_INCREMENT,
    product_code VARCHAR(50) NOT NULL,
    product_name VARCHAR(150) NOT NULL,
    available_quantity INT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_inventory_product_code UNIQUE (product_code),
    CONSTRAINT chk_inventory_quantity
        CHECK (available_quantity >= 0)
);

INSERT INTO inventory
(product_code, product_name, available_quantity)
VALUES
('LAPTOP001', 'Business Laptop', 25),
('MOBILE001', 'Smartphone', 50),
('KEYBOARD001', 'Wireless Keyboard', 100);