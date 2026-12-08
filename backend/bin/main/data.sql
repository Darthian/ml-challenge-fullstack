INSERT INTO products (seller_id, name, category, price, stock, image_url) VALUES
    (1, 'Wireless Mouse', 'Electronics', 19.99, 150, 'https://example-bucket.s3.amazonaws.com/products/mouse.jpg'),
    (1, 'Mechanical Keyboard', 'Electronics', 79.99, 80, 'https://example-bucket.s3.amazonaws.com/products/keyboard.jpg'),
    (1, 'USB-C Hub', 'Electronics', 34.50, 120, 'https://example-bucket.s3.amazonaws.com/products/usb-hub.jpg'),
    (2, 'Running Shoes', 'Apparel', 59.90, 60, 'https://example-bucket.s3.amazonaws.com/products/shoes.jpg'),
    (2, 'Cotton T-Shirt', 'Apparel', 14.99, 300, 'https://example-bucket.s3.amazonaws.com/products/tshirt.jpg'),
    (3, 'Stainless Steel Bottle', 'Home', 12.00, 200, 'https://example-bucket.s3.amazonaws.com/products/bottle.jpg'),
    (3, 'Ceramic Mug Set', 'Home', 24.99, 90, 'https://example-bucket.s3.amazonaws.com/products/mugs.jpg');

INSERT INTO questions (seller_id, order_id, body, state, created_at) VALUES
    (1, 1001, 'Can you confirm when my keyboard will ship?', 'OPEN', CURRENT_TIMESTAMP),
    (1, 1002, 'The mouse arrived, thank you.', 'RESOLVED', CURRENT_TIMESTAMP),
    (1, 1003, 'I need to change my delivery address.', 'BLOCKED', CURRENT_TIMESTAMP),
    (2, 2001, 'Is this shoe model available in another color?', 'OPEN', CURRENT_TIMESTAMP);
