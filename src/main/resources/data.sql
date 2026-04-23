MERGE INTO products (id, name, available_stock, reserved_stock, sold_stock, active, updated_at)
KEY(id)
VALUES
(1, 'Ban phim co', 50, 0, 0, TRUE, CURRENT_TIMESTAMP),
(2, 'Chuot gaming', 30, 0, 0, TRUE, CURRENT_TIMESTAMP),
(3, 'Tai nghe', 20, 0, 0, TRUE, CURRENT_TIMESTAMP);

