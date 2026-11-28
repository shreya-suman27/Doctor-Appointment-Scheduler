-- Run this file once in MySQL (Workbench or command line)
CREATE DATABASE IF NOT EXISTS doctor_db;
USE doctor_db;

CREATE TABLE IF NOT EXISTS doctors (
    id INT PRIMARY KEY,
    name VARCHAR(50),
    speciality VARCHAR(50),
    slots VARCHAR(100)          -- example: 10:00,11:00,12:00
);

CREATE TABLE IF NOT EXISTS appointments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_name VARCHAR(50),
    doctor_id INT,
    appt_date VARCHAR(10),      -- example: 01-12-2026
    appt_time VARCHAR(5),       -- example: 10:00
    FOREIGN KEY (doctor_id) REFERENCES doctors(id),
    -- This line blocks double booking at the database level too
    UNIQUE (doctor_id, appt_date, appt_time)
);

INSERT IGNORE INTO doctors VALUES (1, 'Sharma', 'General Physician', '10:00,11:00,12:00');
INSERT IGNORE INTO doctors VALUES (2, 'Verma', 'Dentist', '14:00,15:00,16:00');
INSERT IGNORE INTO doctors VALUES (3, 'Khan', 'Skin Specialist', '09:00,10:30,13:00');
