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

