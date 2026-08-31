-- Удаляем таблицы в для повторного запуска
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS tickets;
DROP TABLE IF EXISTS flights;
DROP TABLE IF EXISTS routes;
DROP TABLE IF EXISTS cities;
DROP TABLE IF EXISTS luggage_options;
DROP TABLE IF EXISTS priority_options;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

-- Пользователи
CREATE TABLE users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  email VARCHAR(100) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  first_name VARCHAR(50),
  last_name VARCHAR(50),
  role VARCHAR(20) NOT NULL DEFAULT 'CLIENT',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Города
CREATE TABLE cities (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL UNIQUE
);

-- Маршруты
CREATE TABLE routes (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  route_number VARCHAR(20) NOT NULL UNIQUE,
  departure_city_id BIGINT NOT NULL,
  arrival_city_id BIGINT NOT NULL,
  total_seats INT NOT NULL,
  base_price DECIMAL(10,2) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_routes_departure_city FOREIGN KEY (departure_city_id) REFERENCES cities(id),
  CONSTRAINT fk_routes_arrival_city FOREIGN KEY (arrival_city_id) REFERENCES cities(id)
);

-- Рейсы
CREATE TABLE flights (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  flight_number VARCHAR(50) NOT NULL UNIQUE,
  route_id BIGINT NOT NULL,
  departure_time DATETIME NOT NULL,
  arrival_time DATETIME NOT NULL,
  occupied_seats INT NOT NULL DEFAULT 0,
  current_price DECIMAL(10,2) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_flights_route FOREIGN KEY (route_id) REFERENCES routes(id) ON DELETE CASCADE
);

-- Опции багажа
CREATE TABLE luggage_options (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL UNIQUE,
  description TEXT,
  extra_cost DECIMAL(10,2) NOT NULL DEFAULT 0.00
);

-- Опции приоритета
CREATE TABLE priority_options (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL UNIQUE,
  description TEXT,
  extra_cost DECIMAL(10,2) NOT NULL DEFAULT 0.00
);

-- Билеты
CREATE TABLE tickets (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  flight_id BIGINT NOT NULL,
  luggage_option_id BIGINT,
  priority_option_id BIGINT,
  final_price DECIMAL(10,2) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'BOOKED',
  booking_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  payment_time TIMESTAMP NULL,
  CONSTRAINT fk_tickets_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_tickets_flight FOREIGN KEY (flight_id) REFERENCES flights(id) ON DELETE CASCADE,
  CONSTRAINT fk_tickets_luggage FOREIGN KEY (luggage_option_id) REFERENCES luggage_options(id) ON DELETE SET NULL,
  CONSTRAINT fk_tickets_priority FOREIGN KEY (priority_option_id) REFERENCES priority_options(id) ON DELETE SET NULL
);

-- Индексы для ускорения поиска
CREATE INDEX idx_flights_route_departure ON flights(route_id, departure_time);
CREATE INDEX idx_flights_departure_time ON flights(departure_time);
CREATE INDEX idx_tickets_user ON tickets(user_id);
CREATE INDEX idx_tickets_flight ON tickets(flight_id);