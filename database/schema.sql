PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS schema_migrations (
                                                 version TEXT PRIMARY KEY,
                                                 description TEXT NOT NULL,
                                                 applied_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime'))
    );

CREATE TABLE IF NOT EXISTS Clients (
                                       id INTEGER PRIMARY KEY AUTOINCREMENT,
                                       full_name TEXT NOT NULL,
                                       phone TEXT NOT NULL UNIQUE,
                                       email TEXT
);

CREATE TABLE IF NOT EXISTS Cars (
                                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                                    client_id INTEGER NOT NULL,
                                    brand TEXT NOT NULL,
                                    model TEXT NOT NULL,
                                    year INTEGER CHECK (year >= 1900 AND year <= 2030),
    vin TEXT NOT NULL UNIQUE,
    license_plate TEXT NOT NULL UNIQUE,
    FOREIGN KEY (client_id) REFERENCES Clients(id) ON DELETE RESTRICT
    );

CREATE TABLE IF NOT EXISTS Positions (
                                         id INTEGER PRIMARY KEY AUTOINCREMENT,
                                         title TEXT NOT NULL UNIQUE,
                                         base_salary REAL NOT NULL CHECK (base_salary >= 0)
    );

CREATE TABLE IF NOT EXISTS Employees (
                                         id INTEGER PRIMARY KEY AUTOINCREMENT,
                                         position_id INTEGER NOT NULL,
                                         full_name TEXT NOT NULL,
                                         phone TEXT NOT NULL,
                                         hire_date TEXT NOT NULL DEFAULT (date('now')),
    FOREIGN KEY (position_id) REFERENCES Positions(id) ON DELETE RESTRICT
    );

CREATE TABLE IF NOT EXISTS Services (
                                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                                        name TEXT NOT NULL,
                                        description TEXT,
                                        price REAL NOT NULL CHECK (price >= 0)
    );

CREATE TABLE IF NOT EXISTS Orders (
                                      id INTEGER PRIMARY KEY AUTOINCREMENT,
                                      client_id INTEGER NOT NULL,
                                      car_id INTEGER NOT NULL,
                                      employee_id INTEGER NOT NULL,
                                      created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
    status TEXT NOT NULL DEFAULT 'Принят',
    total_cost REAL NOT NULL DEFAULT 0.00,
    FOREIGN KEY (client_id) REFERENCES Clients(id) ON DELETE RESTRICT,
    FOREIGN KEY (car_id) REFERENCES Cars(id) ON DELETE RESTRICT,
    FOREIGN KEY (employee_id) REFERENCES Employees(id) ON DELETE RESTRICT
    );

CREATE TABLE IF NOT EXISTS Order_Services (
                                              id INTEGER PRIMARY KEY AUTOINCREMENT,
                                              order_id INTEGER NOT NULL,
                                              service_id INTEGER NOT NULL,
                                              quantity INTEGER NOT NULL DEFAULT 1 CHECK (quantity > 0),
    fixed_price REAL NOT NULL CHECK (fixed_price >= 0),
    FOREIGN KEY (order_id) REFERENCES Orders(id) ON DELETE CASCADE,
    FOREIGN KEY (service_id) REFERENCES Services(id) ON DELETE RESTRICT
    );

INSERT OR IGNORE INTO schema_migrations (version, description)
VALUES ('V1', 'Создание 7 таблиц ИС Автосервис и начальное заполнение данных');

INSERT OR IGNORE INTO Clients (full_name, phone, email) VALUES
('Иванов Сергей Петрович', '+79181112233', 'ivanov@mail.ru'),
('Смирнова Елена Викторовна', '+79184445566', 'smirnova@yandex.ru');

INSERT OR IGNORE INTO Cars (client_id, brand, model, year, vin, license_plate) VALUES
(1, 'Toyota', 'Camry', 2019, 'JTNB11HK103012345', 'А123ВС123'),
(2, 'Kia', 'Rio', 2021, 'Z94C241BBMR123456', 'К456МН123');

INSERT OR IGNORE INTO Positions (title, base_salary) VALUES
('Мастер-приемщик', 65000.00),
('Автомеханик', 75000.00);

INSERT OR IGNORE INTO Employees (position_id, full_name, phone, hire_date) VALUES
(1, 'Соколов Андрей Николаевич', '+79001002030', '2023-03-15'),
(2, 'Морозов Виктор Иванович', '+79004005060', '2022-08-01');

INSERT OR IGNORE INTO Services (name, description, price) VALUES
('Замена масла и фильтра', 'Слив отработанного масла, установка фильтра, заливка масла', 1500.00),
('Компьютерная диагностика', 'Считывание и расшифровка ошибок ЭБУ', 2000.00);

INSERT OR IGNORE INTO Orders (client_id, car_id, employee_id, status, total_cost) VALUES
(1, 1, 2, 'В работе', 3500.00);

INSERT OR IGNORE INTO Order_Services (order_id, service_id, quantity, fixed_price) VALUES
(1, 1, 1, 1500.00),
(1, 2, 1, 2000.00);
