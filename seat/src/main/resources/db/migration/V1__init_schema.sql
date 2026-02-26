CREATE TABLE batch (
    id BIGSERIAL PRIMARY KEY,
    batch_name VARCHAR(20) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE employee (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    employee_id VARCHAR(50) NOT NULL UNIQUE,
    batch_id BIGINT NOT NULL REFERENCES batch(id),
    is_admin BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_employee_email ON employee(email);
CREATE INDEX idx_employee_batch ON employee(batch_id);

CREATE TABLE seat (
    id BIGSERIAL PRIMARY KEY,
    seat_number VARCHAR(20) NOT NULL UNIQUE,
    floor VARCHAR(50),
    zone VARCHAR(50),
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE INDEX idx_seat_active ON seat(is_active);

CREATE TABLE booking (
    id BIGSERIAL PRIMARY KEY,
    employee_id BIGINT NOT NULL REFERENCES employee(id),
    seat_id BIGINT NOT NULL REFERENCES seat(id),
    booking_date DATE NOT NULL,
    booking_type VARCHAR(20) NOT NULL DEFAULT 'ASSIGNED',
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_booking_employee_date UNIQUE (employee_id, booking_date),
    CONSTRAINT uk_booking_seat_date UNIQUE (seat_id, booking_date)
);

CREATE INDEX idx_booking_date ON booking(booking_date);
CREATE INDEX idx_booking_employee_date ON booking(employee_id, booking_date);

CREATE TABLE system_config (
    config_key VARCHAR(100) PRIMARY KEY,
    config_value VARCHAR(500) NOT NULL,
    description VARCHAR(255)
);
