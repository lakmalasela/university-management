USE UniversityDB;
GO

-- 1. DEPARTMENTS (12 Records)
INSERT INTO Departments (name) VALUES 
('Computer Science'), ('Mechanical Engineering'), ('Business Administration'), 
('Electrical Engineering'), ('Medicine'), ('Law'), ('Architecture'), 
('Information Technology'), ('Civil Engineering'), ('Mathematics'), 
('Physics'), ('Humanities');

-- 2. LECTURERS (12 Records - Assigned to Depts 1-12)
INSERT INTO Lecturers (name, email, department_id) VALUES 
('Dr. Kamal Perera', 'kamal@uni.lk', 1),
('Prof. Nimal Silva', 'nimal@uni.lk', 2),
('Dr. Sunethra Devi', 'sunethra@uni.lk', 3),
('Mr. Ajith Bandara', 'ajith@uni.lk', 4),
('Dr. Ruwan Dias', 'ruwan@uni.lk', 5),
('Ms. Sanduni Cooray', 'sanduni@uni.lk', 6),
('Prof. Rohan Abey', 'rohan@uni.lk', 7),
('Dr. Namal Jay', 'namal@uni.lk', 8),
('Mr. Kasun Thara', 'kasun@uni.lk', 9),
('Dr. Piyal Fernando', 'piyal@uni.lk', 10),
('Ms. Ishara Hansi', 'ishara@uni.lk', 11),
('Prof. Amal Rathna', 'amal@uni.lk', 12);

-- 3. STUDENTS (12 Records - Assigned to Depts 1-12)
INSERT INTO Students (name, email, department_id, action) VALUES 
('John Doe', 'john@mail.com', 1, 'ACTIVE'),
('Jane Smith', 'jane@mail.com', 2, 'ACTIVE'),
('Arjun Kumar', 'arjun@mail.com', 3, 'ACTIVE'),
('Saman Kumara', 'saman@mail.com', 4, 'ACTIVE'),
('Priya Mani', 'priya@mail.com', 5, 'ACTIVE'),
('David Silva', 'david@mail.com', 6, 'ACTIVE'),
('Emily Rose', 'emily@mail.com', 7, 'ACTIVE'),
('Liam Noah', 'liam@mail.com', 8, 'ACTIVE'),
('Sophia Mia', 'sophia@mail.com', 9, 'ACTIVE'),
('Kaveen Perera', 'kaveen@mail.com', 10, 'ACTIVE'),
('Dilantha J', 'dilantha@mail.com', 11, 'ACTIVE'),
('Nuwan Lakmal', 'nuwan@mail.com', 12, 'ACTIVE');

-- 4. COURSES (12 Records - Assigned to Depts 1-12)
INSERT INTO Courses (name, credits, department_id, action) VALUES 
('Java Programming', 4, 1, 'ACTIVE'),
('Thermodynamics', 3, 2, 'ACTIVE'),
('Financial Accounting', 3, 3, 'ACTIVE'),
('Power Systems', 4, 4, 'ACTIVE'),
('Human Anatomy', 5, 5, 'ACTIVE'),
('Criminal Law', 3, 6, 'ACTIVE'),
('Urban Design', 4, 7, 'ACTIVE'),
('Database Systems', 3, 8, 'ACTIVE'),
('Structural Mechanics', 4, 9, 'ACTIVE'),
('Linear Algebra', 3, 10, 'ACTIVE'),
('Quantum Physics', 4, 11, 'ACTIVE'),
('Philosophy 101', 2, 12, 'ACTIVE');

-- 5. ENROLLMENTS (12 Records - Mapping Students to Courses)
INSERT INTO Enrollments (student_id, course_id, grade, action) VALUES 
(1, 1, 'A', 'ACTIVE'), (2, 2, 'B', 'ACTIVE'), (3, 3, 'A-', 'ACTIVE'),
(4, 4, 'C', 'ACTIVE'), (5, 5, 'B+', 'ACTIVE'), (6, 6, 'A', 'ACTIVE'),
(7, 7, 'B', 'ACTIVE'), (8, 8, 'A', 'ACTIVE'), (9, 9, 'B-', 'ACTIVE'),
(10, 10, 'C+', 'ACTIVE'), (11, 11, 'A', 'ACTIVE'), (12, 12, 'B', 'ACTIVE');

-- 6. COURSE ASSIGNMENTS (12 Records - Mapping Lecturers to Courses)
INSERT INTO CourseAssignments (lecturer_id, course_id, action) VALUES 
(1, 1, 'ACTIVE'), (2, 2, 'ACTIVE'), (3, 3, 'ACTIVE'), (4, 4, 'ACTIVE'),
(5, 5, 'ACTIVE'), (6, 6, 'ACTIVE'), (7, 7, 'ACTIVE'), (8, 8, 'ACTIVE'),
(9, 9, 'ACTIVE'), (10, 10, 'ACTIVE'), (11, 11, 'ACTIVE'), (12, 12, 'ACTIVE');