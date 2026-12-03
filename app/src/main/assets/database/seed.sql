INSERT OR IGNORE INTO categories (userId, id, name, type, iconName, colorHex, isDefault) VALUES
('{{uid}}', 'cat_1', 'Ăn uống', 'EXPENSE', 'Restaurant', '#FF5722', 1),
('{{uid}}', 'cat_2', 'Di chuyển', 'EXPENSE', 'DirectionsCar', '#2196F3', 1),
('{{uid}}', 'cat_3', 'Mua sắm', 'EXPENSE', 'ShoppingBag', '#E91E63', 1),
('{{uid}}', 'cat_4', 'Giải trí', 'EXPENSE', 'Movie', '#9C27B0', 1),
('{{uid}}', 'cat_5', 'Hóa đơn & Tiện ích', 'EXPENSE', 'Receipt', '#FF9800', 1),
('{{uid}}', 'cat_6', 'Y tế & Sức khỏe', 'EXPENSE', 'LocalHospital', '#F44336', 1),
('{{uid}}', 'cat_7', 'Giáo dục', 'EXPENSE', 'School', '#3F51B5', 1),
('{{uid}}', 'cat_8', 'Tiền lương', 'INCOME', 'Payments', '#4CAF50', 1),
('{{uid}}', 'cat_9', 'Tiền thưởng', 'INCOME', 'CardGiftcard', '#009688', 1),
('{{uid}}', 'cat_10', 'Đầu tư', 'INCOME', 'TrendingUp', '#00BCD4', 1),
('{{uid}}', 'cat_11', 'Thu nhập khác', 'INCOME', 'AttachMoney', '#8BC34A', 1);

INSERT OR IGNORE INTO seeded_users (userId) VALUES ('{{uid}}');
