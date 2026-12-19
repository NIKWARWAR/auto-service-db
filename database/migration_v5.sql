PRAGMA foreign_keys = ON;

BEGIN TRANSACTION;

DELETE FROM Employees
WHERE id NOT IN (
    SELECT MIN(id)
    FROM Employees
    GROUP BY position_id, full_name, phone, hire_date
);

CREATE UNIQUE INDEX IF NOT EXISTS idx_employees_unique
ON Employees (
    position_id,
    full_name,
    COALESCE(phone, ''),
    COALESCE(hire_date, '')
);

INSERT OR IGNORE INTO schema_migrations (version, description)
VALUES ('V5', 'Удаление дубликатов сотрудников и защита от повторного добавления');

COMMIT;
