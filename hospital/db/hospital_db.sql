
-- =========================================
-- MEDICORE HOSPITAL MANAGEMENT SYSTEM
-- DATABASE WITH DEFAULT DATA
-- Compatible with original server.js
-- =========================================

DROP DATABASE IF EXISTS hospital_db;

CREATE DATABASE hospital_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE hospital_db;

-- =========================================
-- 1. DEPARTMENTS
-- =========================================

CREATE TABLE departments (
    department_id INT AUTO_INCREMENT PRIMARY KEY,
    department_name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255)
) ENGINE=InnoDB;

-- =========================================
-- 2. DOCTORS
-- =========================================

CREATE TABLE doctors (
    doctor_id INT AUTO_INCREMENT PRIMARY KEY,
    doctor_name VARCHAR(100) NOT NULL,
    specialization VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    department_id INT,
    email VARCHAR(100),
    joining_date DATE DEFAULT (CURRENT_DATE),

    FOREIGN KEY (department_id)
    REFERENCES departments(department_id)
    ON DELETE SET NULL
    ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =========================================
-- 3. PATIENTS
-- =========================================

CREATE TABLE patients (
    patient_id INT AUTO_INCREMENT PRIMARY KEY,
    patient_name VARCHAR(100) NOT NULL,
    age INT NOT NULL,
    gender ENUM('Male', 'Female', 'Other') NOT NULL,
    phone VARCHAR(15) NOT NULL,
    blood_group VARCHAR(5),
    address VARCHAR(255),
    registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- =========================================
-- 4. ROOMS
-- =========================================

CREATE TABLE rooms (
    room_id INT AUTO_INCREMENT PRIMARY KEY,
    room_number VARCHAR(20) NOT NULL UNIQUE,
    room_type ENUM('General', 'Private', 'ICU', 'Emergency') NOT NULL,
    daily_charge DECIMAL(10,2) NOT NULL DEFAULT 0,
    status ENUM('Available', 'Occupied') DEFAULT 'Available'
) ENGINE=InnoDB;

-- =========================================
-- 5. ADMISSIONS
-- =========================================

CREATE TABLE admissions (
    admission_id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    doctor_id INT NOT NULL,
    room_id INT NOT NULL,
    admission_date DATE NOT NULL,
    reason VARCHAR(255),
    status ENUM('Active', 'Discharged') DEFAULT 'Active',

    FOREIGN KEY (patient_id)
    REFERENCES patients(patient_id)
    ON DELETE CASCADE
    ON UPDATE CASCADE,

    FOREIGN KEY (doctor_id)
    REFERENCES doctors(doctor_id)
    ON DELETE CASCADE
    ON UPDATE CASCADE,

    FOREIGN KEY (room_id)
    REFERENCES rooms(room_id)
    ON DELETE CASCADE
    ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =========================================
-- 6. BILLS
-- =========================================

CREATE TABLE bills (
    bill_id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    admission_id INT,
    amount DECIMAL(10,2) NOT NULL,
    bill_date DATE NOT NULL,
    payment_status ENUM('Paid', 'Pending') DEFAULT 'Pending',

    FOREIGN KEY (patient_id)
    REFERENCES patients(patient_id)
    ON DELETE CASCADE
    ON UPDATE CASCADE,

    FOREIGN KEY (admission_id)
    REFERENCES admissions(admission_id)
    ON DELETE CASCADE
    ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =========================================
-- 7. DISCHARGES
-- =========================================

CREATE TABLE discharges (
    discharge_id INT AUTO_INCREMENT PRIMARY KEY,
    admission_id INT NOT NULL UNIQUE,
    discharge_date DATE NOT NULL,
    discharge_summary TEXT,

    FOREIGN KEY (admission_id)
    REFERENCES admissions(admission_id)
    ON DELETE CASCADE
    ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =========================================
-- DEFAULT DEPARTMENTS
-- =========================================

INSERT INTO departments (department_name, description)
VALUES
('Cardiology', 'Heart and cardiovascular care'),
('Neurology', 'Brain and nervous system care'),
('General Medicine', 'General medical treatment'),
('Orthopedics', 'Bone and joint treatment'),
('Pediatrics', 'Child healthcare');

-- =========================================
-- DEFAULT DOCTORS
-- =========================================

INSERT INTO doctors
(doctor_name, specialization, phone, department_id, email)
VALUES
('Dr. Rahul Sharma', 'Cardiologist', '9876543210', 1, 'rahul@medicore.com'),
('Dr. Priya Patel', 'Neurologist', '9876543211', 2, 'priya@medicore.com'),
('Dr. Amit Verma', 'General Physician', '9876543212', 3, 'amit@medicore.com');

-- =========================================
-- DEFAULT PATIENTS
-- =========================================

INSERT INTO patients
(patient_name, age, gender, phone, blood_group, address)
VALUES
('Aarav Mehta', 25, 'Male', '9876500001', 'A+', 'Pune'),
('Sneha Joshi', 30, 'Female', '9876500002', 'B+', 'Mumbai'),
('Rohan Patil', 42, 'Male', '9876500003', 'O+', 'Pimpri');

-- =========================================
-- DEFAULT ROOMS
-- All rooms start as Available
-- =========================================

INSERT INTO rooms
(room_number, room_type, daily_charge, status)
VALUES
('101', 'General', 1500, 'Available'),
('102', 'Private', 3000, 'Available'),
('103', 'ICU', 5000, 'Available'),
('104', 'Emergency', 2500, 'Available'),
('105', 'General', 1500, 'Available');

-- =========================================
-- DEFAULT ADMISSIONS
-- Sample records are already discharged
-- =========================================

INSERT INTO admissions
(patient_id, doctor_id, room_id, admission_date, reason, status)
VALUES
(1, 1, 1, '2026-11-10', 'Regular heart checkup', 'Discharged'),
(2, 2, 2, '2026-11-12', 'Neurological examination', 'Discharged');

-- =========================================
-- DEFAULT BILLS
-- =========================================

INSERT INTO bills
(patient_id, admission_id, amount, bill_date, payment_status)
VALUES
(1, 1, 5000, '2026-11-12', 'Paid'),
(2, 2, 7500, '2026-11-14', 'Pending');

-- =========================================
-- DEFAULT DISCHARGES
-- =========================================

INSERT INTO discharges
(admission_id, discharge_date, discharge_summary)
VALUES
(1, '2026-11-12', 'Patient recovered and discharged.'),
(2, '2026-11-14', 'Patient condition stable.');

-- =========================================
-- VERIFY DATABASE
-- =========================================

SHOW TABLES;

SELECT * FROM departments;
SELECT * FROM doctors;
SELECT * FROM patients;
SELECT * FROM rooms;
SELECT * FROM admissions;
SELECT * FROM bills;
SELECT * FROM discharges;
