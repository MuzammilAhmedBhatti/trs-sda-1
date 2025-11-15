-- Database Schema for Ticket Reservation System (TRS)

-- Users Table
CREATE TABLE IF NOT EXISTS Users (
    user_id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(20) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'CUSTOMER', 'SUPPORT'))
);

-- Movies Table
CREATE TABLE IF NOT EXISTS Movies (
    movie_id SERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    genre VARCHAR(100),
    duration INT NOT NULL, -- in minutes
    rating VARCHAR(10),
    description TEXT
);

-- Experience Types (2D, 3D, IMAX, etc.)
CREATE TABLE IF NOT EXISTS ExperienceTypes (
    experience_id SERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    price_multiplier DECIMAL(3, 2) DEFAULT 1.0
);

-- Schedules Table
CREATE TABLE IF NOT EXISTS Schedules (
    schedule_id SERIAL PRIMARY KEY,
    movie_id INT REFERENCES Movies(movie_id) ON DELETE CASCADE,
    experience_id INT REFERENCES ExperienceTypes(experience_id),
    show_date DATE NOT NULL,
    show_time TIME NOT NULL,
    hall_name VARCHAR(50)
);

-- Seats Table
CREATE TABLE IF NOT EXISTS Seats (
    seat_id SERIAL PRIMARY KEY,
    schedule_id INT REFERENCES Schedules(schedule_id) ON DELETE CASCADE,
    seat_number VARCHAR(10) NOT NULL,
    seat_type VARCHAR(20) DEFAULT 'STANDARD', -- STANDARD, VIP
    is_available BOOLEAN DEFAULT TRUE,
    UNIQUE(schedule_id, seat_number)
);

-- Bookings Table
CREATE TABLE IF NOT EXISTS Bookings (
    booking_id SERIAL PRIMARY KEY,
    user_id INT REFERENCES Users(user_id) ON DELETE CASCADE,
    schedule_id INT REFERENCES Schedules(schedule_id),
    booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) DEFAULT 'PENDING', -- PENDING, CONFIRMED, CANCELLED
    total_amount DECIMAL(10, 2) NOT NULL
);

-- Payments Table
CREATE TABLE IF NOT EXISTS Payments (
    payment_id SERIAL PRIMARY KEY,
    booking_id INT REFERENCES Bookings(booking_id) ON DELETE CASCADE,
    amount DECIMAL(10, 2) NOT NULL,
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    payment_method VARCHAR(50), -- CARD, WALLET, BANK_TRANSFER
    status VARCHAR(20) DEFAULT 'SUCCESS'
);

-- Tickets Table
CREATE TABLE IF NOT EXISTS Tickets (
    ticket_id SERIAL PRIMARY KEY,
    booking_id INT REFERENCES Bookings(booking_id) ON DELETE CASCADE,
    seat_id INT REFERENCES Seats(seat_id),
    issue_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Discounts/Promotions Table
CREATE TABLE IF NOT EXISTS Discounts (
    discount_id SERIAL PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,
    percentage DECIMAL(5, 2) NOT NULL,
    expiry_date DATE NOT NULL
);

-- Notifications Table
CREATE TABLE IF NOT EXISTS Notifications (
    notification_id SERIAL PRIMARY KEY,
    user_id INT REFERENCES Users(user_id) ON DELETE CASCADE,
    message TEXT NOT NULL,
    date_sent TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_read BOOLEAN DEFAULT FALSE
);

-- Support Requests Table
CREATE TABLE IF NOT EXISTS SupportRequests (
    request_id SERIAL PRIMARY KEY,
    user_id INT REFERENCES Users(user_id),
    subject VARCHAR(255),
    message TEXT NOT NULL,
    status VARCHAR(20) DEFAULT 'OPEN', -- OPEN, CLOSED, IN_PROGRESS
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Initial Data Seeding
INSERT INTO ExperienceTypes (name, price_multiplier) VALUES 
('2D', 1.0), 
('3D', 1.2), 
('IMAX', 1.5), 
('Dolby Atmos', 1.4)
ON CONFLICT DO NOTHING;

-- Default Admin User (Password: admin123)
-- In a real app, passwords should be hashed. For this demo, we store plain text or simple hash.
INSERT INTO Users (name, email, phone, password, role) VALUES 
('System Admin', 'admin@trs.com', '0000000000', 'admin123', 'ADMIN')
ON CONFLICT DO NOTHING;
