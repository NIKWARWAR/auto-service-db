PRAGMA foreign_keys = ON;

BEGIN TRANSACTION;

-- Исправление привязки исходных услуг к заказам
UPDATE Order_Services
SET order_id = 2
WHERE id IN (3, 4) AND order_id = 1;

UPDATE Order_Services
SET order_id = 3
WHERE id IN (5, 6) AND order_id = 1;

UPDATE Order_Services
SET order_id = 4
WHERE id IN (7, 8) AND order_id = 1;

-- Регистрация миграции
INSERT OR IGNORE INTO schema_migrations(version, description)
VALUES ('V4', 'Исправление привязки исходных услуг к заказам');

COMMIT;