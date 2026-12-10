-- Zenda Activate Now Assessment - MySQL Schema
-- Target: MySQL 8.0+

CREATE DATABASE IF NOT EXISTS zenda_activation
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE zenda_activation;

CREATE TABLE IF NOT EXISTS schools (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    code VARCHAR(50) NOT NULL,
    logo_url VARCHAR(255) NULL,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_schools_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS students (
    id BIGINT NOT NULL AUTO_INCREMENT,
    school_id BIGINT NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    grade VARCHAR(100) NOT NULL,
    avatar_url VARCHAR(255) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_students_school_id (school_id),
    CONSTRAINT fk_students_school
        FOREIGN KEY (school_id) REFERENCES schools (id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS fee_details (
    id BIGINT NOT NULL AUTO_INCREMENT,
    school_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    annual_fee DECIMAL(12, 2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'INR',
    interest_rate DECIMAL(5, 2) NOT NULL DEFAULT 0.00,
    credit_line_label VARCHAR(150) NOT NULL,
    promo_headline VARCHAR(200) NOT NULL,
    offer_code VARCHAR(50) NULL,
    banner_image_url VARCHAR(255) NULL,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_fee_details_student_id (student_id),
    KEY idx_fee_details_school_id (school_id),
    KEY idx_fee_details_school_active (school_id, is_active),
    KEY idx_fee_details_student_active (student_id, is_active),
    CONSTRAINT chk_fee_details_annual_fee CHECK (annual_fee >= 0.00),
    CONSTRAINT chk_fee_details_interest_rate CHECK (interest_rate >= 0.00),
    CONSTRAINT fk_fee_details_school
        FOREIGN KEY (school_id) REFERENCES schools (id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_fee_details_student
        FOREIGN KEY (student_id) REFERENCES students (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS activations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    fee_detail_id BIGINT NOT NULL,
    name_as_per_pan VARCHAR(150) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(150) NOT NULL,
    pan VARCHAR(255) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVATED',
    activated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_activations_student_id (student_id),
    UNIQUE KEY uk_activations_student_fee (student_id, fee_detail_id),
    KEY idx_activations_fee_detail_id (fee_detail_id),
    KEY idx_activations_status (status),
    KEY idx_activations_email (email),
    CONSTRAINT chk_activations_status CHECK (status IN ('NOT_ACTIVATED', 'ACTIVATED')),
    CONSTRAINT fk_activations_student
        FOREIGN KEY (student_id) REFERENCES students (id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_activations_fee_detail
        FOREIGN KEY (fee_detail_id) REFERENCES fee_details (id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
