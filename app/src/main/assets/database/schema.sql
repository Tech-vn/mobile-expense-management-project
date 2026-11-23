-- =====================================================================
-- schema.sql : cấu trúc 4 bảng của app Ví Thông Minh (SQLite)
-- App chạy file này khi tạo database lần đầu (xem AppDatabase.kt).
-- Không viết chú thích cuối dòng lệnh và không dùng dấu ; trong chuỗi.
-- =====================================================================

DROP TABLE IF EXISTS budgets;
DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;

-- 1. users : tài khoản đăng nhập
CREATE TABLE users (
                       id               TEXT    NOT NULL PRIMARY KEY,
                       fullName         TEXT    NOT NULL,
                       email            TEXT    NOT NULL,
                       passwordHash     TEXT    NOT NULL,
                       salt             TEXT    NOT NULL,
                       createdAtMillis  INTEGER NOT NULL
);
CREATE UNIQUE INDEX index_users_email ON users (email);

-- 2. categories : danh mục thu / chi
CREATE TABLE categories (
                            id         TEXT    NOT NULL PRIMARY KEY,
                            name       TEXT    NOT NULL,
                            type       TEXT    NOT NULL CHECK (type IN ('EXPENSE', 'INCOME')),
                            iconName   TEXT    NOT NULL,
                            colorHex   TEXT    NOT NULL,
                            isDefault  INTEGER NOT NULL DEFAULT 0
);

-- 3. transactions : giao dịch
-- Không có khóa ngoại tới categories: xóa danh mục thì lịch sử giao dịch vẫn còn,
-- tên danh mục đã được lưu sẵn ở cột categoryName.
CREATE TABLE transactions (
                              id            TEXT    NOT NULL PRIMARY KEY,
                              title         TEXT    NOT NULL,
                              amount        REAL    NOT NULL,
                              type          TEXT    NOT NULL CHECK (type IN ('EXPENSE', 'INCOME')),
                              categoryId    TEXT    NOT NULL,
                              categoryName  TEXT    NOT NULL,
                              dateMillis    INTEGER NOT NULL,
                              note          TEXT    NOT NULL DEFAULT ''
);
CREATE INDEX index_transactions_categoryId ON transactions (categoryId);
CREATE INDEX index_transactions_dateMillis ON transactions (dateMillis);

-- 4. budgets : ngân sách theo tháng (categoryId NULL = ngân sách tổng của tháng)
CREATE TABLE budgets (
                         id           TEXT NOT NULL PRIMARY KEY,
                         categoryId   TEXT,
                         limitAmount  REAL NOT NULL,
                         monthYear    TEXT NOT NULL
);
CREATE INDEX index_budgets_categoryId ON budgets (categoryId);
CREATE INDEX index_budgets_monthYear  ON budgets (monthYear);
