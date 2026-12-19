PRAGMA foreign_keys = ON;

BEGIN TRANSACTION;

-- Определяем повторяющиеся услуги
CREATE TEMP TABLE service_mapping AS
SELECT
    s.id AS old_id,
    (
        SELECT MIN(s2.id)
        FROM Services s2
        WHERE s2.name = s.name
          AND s2.description IS s.description
          AND s2.price = s.price
    ) AS new_id
FROM Services s;

-- Переносим связи заказов на основные услуги
UPDATE Order_Services
SET service_id = (
    SELECT new_id
    FROM service_mapping
    WHERE old_id = Order_Services.service_id
)
WHERE service_id IN (
    SELECT old_id
    FROM service_mapping
    WHERE old_id != new_id
    );

-- Удаляем повторяющиеся услуги
DELETE FROM Services
WHERE id IN (
    SELECT old_id
    FROM service_mapping
    WHERE old_id != new_id
    );

DROP TABLE service_mapping;

-- Предотвращаем появление одинаковых услуг
CREATE UNIQUE INDEX IF NOT EXISTS idx_services_unique
    ON Services (name, COALESCE(description, ''), price);

INSERT OR IGNORE INTO schema_migrations(version, description)
VALUES ('V3', 'Удаление дубликатов услуг и защита от повторного добавления');

COMMIT;