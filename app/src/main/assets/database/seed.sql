-- =====================================================================
-- seed.sql : dữ liệu cứng (dữ liệu mẫu). Chạy SAU schema.sql.
-- App chạy file này ở lần tạo database đầu tiên và khi bấm "Đặt lại dữ liệu".
-- Giao dịch được tính lùi từ thời điểm chạy: 3600000 = 1 giờ, 86400000 = 1 ngày.
-- =====================================================================

-- Tài khoản demo: demo@chitieu.com / 123456
INSERT OR IGNORE INTO users (id, fullName, email, passwordHash, salt, createdAtMillis) VALUES
('user_demo', 'Minh Anh', 'demo@chitieu.com',
 '457a2ff654a76ac5a19ce5a4e04e5c54ad717e94712db4dc28d54c03d13c452b',
 'a1b2c3d4e5f60718293a4b5c6d7e8f90',
 CAST(strftime('%s','now') AS INTEGER) * 1000);

INSERT OR IGNORE INTO categories (id, name, type, iconName, colorHex, isDefault) VALUES
('cat_1',  'Ăn uống',            'EXPENSE', 'Restaurant',    '#FF5722', 1),
('cat_2',  'Di chuyển',          'EXPENSE', 'DirectionsCar', '#2196F3', 1),
('cat_3',  'Mua sắm',            'EXPENSE', 'ShoppingBag',   '#E91E63', 1),
('cat_4',  'Giải trí',           'EXPENSE', 'Movie',         '#9C27B0', 1),
('cat_5',  'Hóa đơn & Tiện ích', 'EXPENSE', 'Receipt',       '#FF9800', 1),
('cat_6',  'Y tế & Sức khỏe',    'EXPENSE', 'LocalHospital', '#F44336', 1),
('cat_7',  'Giáo dục',           'EXPENSE', 'School',        '#3F51B5', 1),
('cat_8',  'Tiền lương',         'INCOME',  'Payments',      '#4CAF50', 1),
('cat_9',  'Tiền thưởng',        'INCOME',  'CardGiftcard',  '#009688', 1),
('cat_10', 'Đầu tư',             'INCOME',  'TrendingUp',    '#00BCD4', 1),
('cat_11', 'Thu nhập khác',      'INCOME',  'AttachMoney',   '#8BC34A', 1);

INSERT OR IGNORE INTO transactions (id, title, amount, type, categoryId, categoryName, dateMillis, note) VALUES
('tx_1',  'Nhận lương tháng này',     25000000, 'INCOME',  'cat_8',  'Tiền lương',         CAST(strftime('%s','now') AS INTEGER) * 1000 - 3600000,                 'Lương công ty'),
('tx_2',  'Ăn tối cùng bạn bè',         450000, 'EXPENSE', 'cat_1',  'Ăn uống',            CAST(strftime('%s','now') AS INTEGER) * 1000 - 7200000,                 'Nhà hàng BBQ'),
('tx_8',  'Cà phê sáng',                 45000, 'EXPENSE', 'cat_1',  'Ăn uống',            CAST(strftime('%s','now') AS INTEGER) * 1000 - 14400000,                'Highlands Coffee'),
('tx_3',  'Đổ xăng ô tô',               800000, 'EXPENSE', 'cat_2',  'Di chuyển',          CAST(strftime('%s','now') AS INTEGER) * 1000 - 86400000,                'Trạm xăng Petrolimex'),
('tx_4',  'Mua quần áo mới',           1250000, 'EXPENSE', 'cat_3',  'Mua sắm',            CAST(strftime('%s','now') AS INTEGER) * 1000 - 97200000,                'Uniqlo Store'),
('tx_5',  'Thưởng dự án hoàn thành',   5000000, 'INCOME',  'cat_9',  'Tiền thưởng',        CAST(strftime('%s','now') AS INTEGER) * 1000 - 259200000,               'Thưởng dự án'),
('tx_6',  'Tiền điện nước & Internet', 1650000, 'EXPENSE', 'cat_5',  'Hóa đơn & Tiện ích', CAST(strftime('%s','now') AS INTEGER) * 1000 - 266400000,               'Hóa đơn tháng này'),
('tx_7',  'Xem phim rạp & Bỏng nước',   320000, 'EXPENSE', 'cat_4',  'Giải trí',           CAST(strftime('%s','now') AS INTEGER) * 1000 - 432000000,               'CGV Cinema'),
('tx_9',  'Học phí khóa tiếng Anh',    1200000, 'EXPENSE', 'cat_7',  'Giáo dục',           CAST(strftime('%s','now') AS INTEGER) * 1000 - 518400000,               'Trung tâm ngoại ngữ'),
('tx_10', 'Khám sức khỏe định kỳ',      700000, 'EXPENSE', 'cat_6',  'Y tế & Sức khỏe',    CAST(strftime('%s','now') AS INTEGER) * 1000 - 604800000,               'Bệnh viện'),
('tx_11', 'Lãi đầu tư',                 800000, 'INCOME',  'cat_10', 'Đầu tư',             CAST(strftime('%s','now') AS INTEGER) * 1000 - 691200000,               'Lãi tiết kiệm');

INSERT OR IGNORE INTO budgets (id, categoryId, limitAmount, monthYear) VALUES
('b_overall', NULL,    15000000, strftime('%m/%Y', 'now', 'localtime')),
('b_1',       'cat_1',  4000000, strftime('%m/%Y', 'now', 'localtime')),
('b_2',       'cat_3',  3000000, strftime('%m/%Y', 'now', 'localtime')),
('b_3',       'cat_4',  1500000, strftime('%m/%Y', 'now', 'localtime'));
