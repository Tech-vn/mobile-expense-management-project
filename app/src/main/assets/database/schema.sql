DROP TABLE IF EXISTS seeded_users;
DROP TABLE IF EXISTS budgets;
DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
                       id               TEXT    NOT NULL PRIMARY KEY,
                       fullName         TEXT    NOT NULL,
                       email            TEXT    NOT NULL,
                       passwordHash     TEXT    NOT NULL,
                       salt             TEXT    NOT NULL,
                       createdAtMillis  INTEGER NOT NULL
);
CREATE UNIQUE INDEX index_users_email ON users (email);

CREATE TABLE seeded_users (
                              userId TEXT NOT NULL PRIMARY KEY
);

CREATE TABLE categories (
                            userId     TEXT    NOT NULL,
                            id         TEXT    NOT NULL,
                            name       TEXT    NOT NULL,
                            type       TEXT    NOT NULL CHECK (type IN ('EXPENSE', 'INCOME')),
                            iconName   TEXT    NOT NULL,
                            colorHex   TEXT    NOT NULL,
                            isDefault  INTEGER NOT NULL DEFAULT 0,
                            PRIMARY KEY (userId, id)
);

CREATE TABLE transactions (
                              id            TEXT    NOT NULL PRIMARY KEY,
                              userId        TEXT    NOT NULL,
                              title         TEXT    NOT NULL,
                              amount        REAL    NOT NULL,
                              type          TEXT    NOT NULL CHECK (type IN ('EXPENSE', 'INCOME')),
                              categoryId    TEXT    NOT NULL,
                              categoryName  TEXT    NOT NULL,
                              dateMillis    INTEGER NOT NULL,
                              note          TEXT    NOT NULL DEFAULT ''
);
CREATE INDEX index_transactions_userId ON transactions (userId);
CREATE INDEX index_transactions_categoryId ON transactions (categoryId);
CREATE INDEX index_transactions_dateMillis ON transactions (dateMillis);

CREATE TABLE budgets (
                         id           TEXT NOT NULL PRIMARY KEY,
                         userId       TEXT NOT NULL,
                         categoryId   TEXT,
                         limitAmount  REAL NOT NULL,
                         monthYear    TEXT NOT NULL
);
CREATE INDEX index_budgets_userId ON budgets (userId);
CREATE INDEX index_budgets_categoryId ON budgets (categoryId);
CREATE INDEX index_budgets_monthYear  ON budgets (monthYear);
