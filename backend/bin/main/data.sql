INSERT INTO products (seller_id, name, category, price, stock, image_url) VALUES
    (1, 'Wireless Mouse', 'Electronics', 19.99, 150, 'https://example-bucket.s3.amazonaws.com/products/mouse.jpg'),
    (1, 'Mechanical Keyboard', 'Electronics', 79.99, 80, 'https://example-bucket.s3.amazonaws.com/products/keyboard.jpg'),
    (1, 'USB-C Hub', 'Electronics', 34.50, 120, 'https://example-bucket.s3.amazonaws.com/products/usb-hub.jpg'),
    (2, 'Running Shoes', 'Apparel', 59.90, 60, 'https://example-bucket.s3.amazonaws.com/products/shoes.jpg'),
    (2, 'Cotton T-Shirt', 'Apparel', 14.99, 300, 'https://example-bucket.s3.amazonaws.com/products/tshirt.jpg'),
    (3, 'Stainless Steel Bottle', 'Home', 12.00, 200, 'https://example-bucket.s3.amazonaws.com/products/bottle.jpg'),
    (3, 'Ceramic Mug Set', 'Home', 24.99, 90, 'https://example-bucket.s3.amazonaws.com/products/mugs.jpg');

INSERT INTO users (id, username, password_hash, role) VALUES
    (1, 'Seller1', '$2a$10$qy2uq2Xk9zIy47Fk90Go5Oxrh8tGSg6qE9gx.KhQMNXeNmLRfJf1m', 'SELLER'),
    (2, 'Seller2', '$2a$10$qy2uq2Xk9zIy47Fk90Go5Oxrh8tGSg6qE9gx.KhQMNXeNmLRfJf1m', 'SELLER'),
    (3, 'Seller3', '$2a$10$qy2uq2Xk9zIy47Fk90Go5Oxrh8tGSg6qE9gx.KhQMNXeNmLRfJf1m', 'SELLER'),
    (4, 'OpsLeadershipAdmin', '$2a$10$qy2uq2Xk9zIy47Fk90Go5Oxrh8tGSg6qE9gx.KhQMNXeNmLRfJf1m', 'OPS_LEADERSHIP');

INSERT INTO seller_orders (id, seller_id, buyer_id, buyer_address, status, total_value, created_at) VALUES
    (1001, 1, 'buyer-101', '12 Market Street, Austin, TX', 'ACCEPTED', 79.99, CURRENT_TIMESTAMP),
    (1002, 1, 'buyer-102', '77 Lake Avenue, Boston, MA', 'IN_PREPARATION', 19.99, CURRENT_TIMESTAMP),
    (1003, 1, 'buyer-103', '4 Pine Road, Seattle, WA', 'SHIPPED', 34.50, CURRENT_TIMESTAMP),
    (2001, 2, 'buyer-201', '18 King Street, Denver, CO', 'DELIVERED', 59.90, CURRENT_TIMESTAMP),
    (3001, 3, 'buyer-301', '90 Ocean Drive, Miami, FL', 'ACCEPTED', 24.99, CURRENT_TIMESTAMP);

INSERT INTO questions (seller_id, order_id, product_id, body, state, priority, created_at) VALUES
    (1, 1001, 2, 'Can you confirm when my keyboard will ship?', 'OPEN', 'NORMAL', CURRENT_TIMESTAMP),
    (1, 1002, 1, 'The mouse arrived, thank you.', 'RESOLVED', 'NORMAL', CURRENT_TIMESTAMP),
    (1, 1003, NULL, 'I need to change my delivery address.', 'BLOCKED', 'HIGH_PRIORITY', CURRENT_TIMESTAMP),
    (2, 2001, 4, 'Is this shoe model available in another color?', 'OPEN', 'NORMAL', CURRENT_TIMESTAMP);
