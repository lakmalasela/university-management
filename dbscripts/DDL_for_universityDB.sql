-- CREATE DATABASE UniversityDB; GO

USE UniversityDB;
GO

-- =========================
-- 1. DEPARTMENTS
-- =========================
CREATE TABLE Departments (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

-- =========================
-- 2. LECTURERS
-- =========================
CREATE TABLE Lecturers (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    department_id INT NOT NULL,
    FOREIGN KEY (department_id) REFERENCES Departments(id)
);

-- =========================
-- 3. STUDENTS
-- =========================
CREATE TABLE Students (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    department_id INT NOT NULL,
	action VARCHAR(50),
    FOREIGN KEY (department_id) REFERENCES Departments(id)
);

-- =========================
-- 4. COURSES
-- =========================
CREATE TABLE Courses (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    credits INT CHECK (credits > 0),
    department_id INT NOT NULL,
	action VARCHAR(50),
    FOREIGN KEY (department_id) REFERENCES Departments(id)
);

-- =========================
-- 5. ENROLLMENTS
-- =========================
CREATE TABLE Enrollments (
    id INT IDENTITY(1,1) PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
	action VARCHAR(50),
    grade VARCHAR(2),

    FOREIGN KEY (student_id) REFERENCES Students(id),
    FOREIGN KEY (course_id) REFERENCES Courses(id),

    CONSTRAINT UQ_Student_Course UNIQUE (student_id, course_id)
);

-- =========================
-- 6. COURSE ASSIGNMENTS
-- =========================
CREATE TABLE CourseAssignments (
    id INT IDENTITY(1,1) PRIMARY KEY,
    lecturer_id INT NOT NULL,
    course_id INT NOT NULL,
	action VARCHAR(50),
    FOREIGN KEY (lecturer_id) REFERENCES Lecturers(id),
    FOREIGN KEY (course_id) REFERENCES Courses(id),

    CONSTRAINT UQ_Lecturer_Course UNIQUE (lecturer_id, course_id)
);