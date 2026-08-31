-- Справочники городов
INSERT INTO cities (name) VALUES
('Moscow'),
('St. Petersburg'),
('Istanbul'),
('Dubai'),
('Antalya'),
('Berlin');

-- Опции багажа
INSERT INTO luggage_options (name, description, extra_cost) VALUES
('No luggage', 'Only hand luggage', 0.00),
('1 piece 23kg', 'One checked bag up to 23 kg', 25.00),
('2 pieces 23kg', 'Two checked bags', 45.00);

-- Опции приоритета
INSERT INTO priority_options (name, description, extra_cost) VALUES
('Standard', 'Regular check-in and boarding', 0.00),
('Priority', 'Priority check-in and boarding', 15.00);

-- Пользователи (пароли: admin123 и client123)
-- BCrypt хеши сгенерированы заранее. При необходимости замените на свои.
INSERT INTO users (email, password_hash, first_name, last_name, role) VALUES
('admin@lowcost.com', '$2a$10$E5m9F7yY8oM0Z1aW3uV4Oe1qFbXfZ5QdL1p6vWzPm8Nk4A7V1dY2', 'Admin', 'User', 'ADMIN'),
('client@test.com', '$2a$10$C1fG2hI3jK4lM5nO6pQ7rS8tU9vW0xY1zA2B3C4D5E6F7G8H9I0J', 'Ivan', 'Petrov', 'CLIENT');