CREATE DATABASE IF NOT EXISTS academic_erp;
USE academic_erp;

-- Users & role mapping
CREATE TABLE app_users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    role VARCHAR(50) NOT NULL
);

-- Academic lookups
CREATE TABLE Domains (
    domain_id INT AUTO_INCREMENT PRIMARY KEY,
    program VARCHAR(100) NOT NULL,
    batch VARCHAR(50) NOT NULL,
    capacity INT NOT NULL,
    qualification VARCHAR(255)
);

CREATE TABLE Specialisation (
    specialisation_id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    year INT,
    credits_required INT
);

CREATE TABLE Courses (
    course_id INT AUTO_INCREMENT PRIMARY KEY,
    course_code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    year INT,
    term VARCHAR(50),
    faculty VARCHAR(100),
    credits INT NOT NULL,
    capacity INT
);

CREATE TABLE Grades (
    grade_id INT AUTO_INCREMENT PRIMARY KEY,
    letter_grade VARCHAR(10) NOT NULL,
    grade_points DECIMAL(4, 2) NOT NULL,
    comment VARCHAR(255)
);

-- Students and course enrollments
CREATE TABLE Students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    roll_number VARCHAR(50) NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    photograph_path VARCHAR(500),
    cgpa DECIMAL(4, 2) DEFAULT 0.00,
    total_credits INT DEFAULT 0,
    graduation_year INT,
    domain INT,
    specialisation INT,
    placement_id INT
);

CREATE TABLE Student_Courses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    grade_id INT,
    comments VARCHAR(255)
);

-- Organisations and placements
CREATE TABLE Organisations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    address TEXT
);

CREATE TABLE Placement (
    id INT AUTO_INCREMENT PRIMARY KEY,
    organisation INT NOT NULL,
    profile VARCHAR(150) NOT NULL,
    description TEXT,
    intake INT NOT NULL,
    minimum_grade DECIMAL(4, 2)
);

CREATE TABLE Placement_Filter (
    id INT AUTO_INCREMENT PRIMARY KEY,
    placement_id INT NOT NULL,
    specialisation INT,
    domain INT
);

CREATE TABLE Placement_Student (
    id INT AUTO_INCREMENT PRIMARY KEY,
    placement_id INT NOT NULL,
    student_id INT NOT NULL,
    cv_application VARCHAR(500) NOT NULL,
    about TEXT,
    acceptance BOOLEAN DEFAULT NULL,
    comments TEXT,
    date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_placement_student (placement_id, student_id)
);