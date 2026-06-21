-- =====================================================================
-- 02_seed_data.sql
-- Sample data for the Multi-College Management System
--
-- Usage:
--   psql -U college_admin -d college_management_db -f 02_seed_data.sql
-- =====================================================================

-- ---------------------------------------------------------------------
-- COLLEGES
-- ---------------------------------------------------------------------
INSERT INTO colleges (college_code, name, address, city, state, pincode, country, email, phone, website, established_date, principal_name, status, accreditation, logo_url)
VALUES
('GIT001', 'Greenfield Institute of Technology', '12 Innovation Drive', 'Pune', 'Maharashtra', '411001', 'India', 'info@greenfieldtech.edu', '+91-20-25551234', 'https://greenfieldtech.edu', '1998-06-15', 'Dr. Anjali Mehta', 'ACTIVE', 'NAAC A++', NULL),
('RNU002', 'Riverside National University', '88 University Avenue', 'Bengaluru', 'Karnataka', '560001', 'India', 'contact@riversidenu.edu', '+91-80-25557788', 'https://riversidenu.edu', '1985-08-01', 'Dr. Sanjay Kapoor', 'ACTIVE', 'NAAC A+', NULL),
('SCT003', 'Sunrise College of Technology', '4 Tech Park Road', 'Hyderabad', 'Telangana', '500001', 'India', 'admin@sunrisetech.edu', '+91-40-25559900', 'https://sunrisetech.edu', '2005-07-20', 'Dr. Kavitha Reddy', 'ACTIVE', 'NBA Accredited', NULL),
('MMC004', 'Meridian Medical College', '21 Health Sciences Blvd', 'Chennai', 'Tamil Nadu', '600001', 'India', 'office@meridianmed.edu', '+91-44-25556677', 'https://meridianmed.edu', '1972-03-10', 'Dr. Ramesh Iyer', 'ACTIVE', 'NMC Approved', NULL);

-- ---------------------------------------------------------------------
-- DEPARTMENTS (College 1: Greenfield Institute of Technology)
-- ---------------------------------------------------------------------
INSERT INTO departments (department_code, name, hod_name, description, established_year, college_id) VALUES
('CSE', 'Computer Science & Engineering', 'Dr. Neha Sharma', 'Focuses on software engineering, AI, and systems design.', 1999, 1),
('ECE', 'Electronics & Communication Engineering', 'Dr. Vikram Singh', 'Covers embedded systems, VLSI, and communication networks.', 2000, 1),
('MECH', 'Mechanical Engineering', 'Dr. Arjun Nair', 'Core mechanical design, thermodynamics, and manufacturing.', 1998, 1),
('CIVIL', 'Civil Engineering', 'Dr. Priya Menon', 'Structural engineering, construction management, and surveying.', 2001, 1);

-- DEPARTMENTS (College 2: Riverside National University)
INSERT INTO departments (department_code, name, hod_name, description, established_year, college_id) VALUES
('BBA', 'Business Administration', 'Dr. Karthik Rao', 'Management, finance, and entrepreneurship programs.', 1986, 2),
('ECO', 'Economics', 'Dr. Lakshmi Iyer', 'Applied economics, econometrics, and public policy.', 1985, 2),
('PSY', 'Psychology', 'Dr. Meera Pillai', 'Clinical, cognitive, and organizational psychology.', 1990, 2);

-- DEPARTMENTS (College 3: Sunrise College of Technology)
INSERT INTO departments (department_code, name, hod_name, description, established_year, college_id) VALUES
('IT', 'Information Technology', 'Dr. Suresh Babu', 'Cloud computing, networking, and information systems.', 2006, 3),
('AIML', 'Artificial Intelligence & Machine Learning', 'Dr. Divya Krishnan', 'AI, ML, and data science specialization.', 2018, 3);

-- DEPARTMENTS (College 4: Meridian Medical College)
INSERT INTO departments (department_code, name, hod_name, description, established_year, college_id) VALUES
('GMED', 'General Medicine', 'Dr. Ramesh Iyer', 'MBBS and general medical training.', 1972, 4),
('SURG', 'Surgery', 'Dr. Anitha Krishnan', 'Surgical sciences and clinical practice.', 1975, 4);

-- ---------------------------------------------------------------------
-- COURSES (College 1 - departments 1..4)
-- ---------------------------------------------------------------------
INSERT INTO courses (course_code, course_name, credit_hours, semester, course_type, description, max_seats, status, college_id, department_id) VALUES
('CSE101', 'Data Structures & Algorithms', 4, '3', 'CORE', 'Fundamentals of data structures, complexity analysis, and algorithm design.', 60, 'ACTIVE', 1, 1),
('CSE102', 'Database Management Systems', 4, '4', 'CORE', 'Relational model, SQL, normalization, and transaction management.', 60, 'ACTIVE', 1, 1),
('CSE201', 'Operating Systems', 3, '5', 'CORE', 'Process management, memory management, and file systems.', 55, 'ACTIVE', 1, 1),
('CSE301', 'Machine Learning', 3, '6', 'ELECTIVE', 'Supervised and unsupervised learning techniques.', 40, 'ACTIVE', 1, 1),
('ECE101', 'Digital Electronics', 4, '3', 'CORE', 'Logic gates, combinational and sequential circuits.', 50, 'ACTIVE', 1, 2),
('ECE201', 'Signals and Systems', 3, '4', 'CORE', 'Continuous and discrete time signal analysis.', 50, 'ACTIVE', 1, 2),
('MECH101', 'Thermodynamics', 4, '3', 'CORE', 'Laws of thermodynamics and energy systems.', 45, 'ACTIVE', 1, 3),
('MECH201', 'Fluid Mechanics', 3, '4', 'CORE', 'Fluid statics, dynamics, and applications.', 45, 'ACTIVE', 1, 3),
('CIVIL101', 'Structural Analysis', 4, '3', 'CORE', 'Analysis of determinate and indeterminate structures.', 40, 'ACTIVE', 1, 4),
('CIVIL201', 'Geotechnical Engineering', 3, '4', 'CORE', 'Soil mechanics and foundation engineering.', 40, 'ACTIVE', 1, 4);

-- COURSES (College 2 - departments 5..7)
INSERT INTO courses (course_code, course_name, credit_hours, semester, course_type, description, max_seats, status, college_id, department_id) VALUES
('BBA101', 'Principles of Management', 3, '1', 'CORE', 'Foundations of organizational management.', 70, 'ACTIVE', 2, 5),
('BBA201', 'Financial Accounting', 4, '2', 'CORE', 'Accounting principles and financial statement analysis.', 70, 'ACTIVE', 2, 5),
('ECO101', 'Microeconomics', 3, '1', 'CORE', 'Consumer theory, market structures, and pricing.', 60, 'ACTIVE', 2, 6),
('ECO201', 'Macroeconomics', 3, '2', 'CORE', 'National income, inflation, and monetary policy.', 60, 'ACTIVE', 2, 6),
('PSY101', 'Introduction to Psychology', 3, '1', 'CORE', 'Overview of psychological theories and methods.', 65, 'ACTIVE', 2, 7);

-- COURSES (College 3 - departments 8..9)
INSERT INTO courses (course_code, course_name, credit_hours, semester, course_type, description, max_seats, status, college_id, department_id) VALUES
('IT101', 'Cloud Computing Fundamentals', 3, '3', 'CORE', 'IaaS, PaaS, SaaS and cloud deployment models.', 50, 'ACTIVE', 3, 8),
('IT201', 'Computer Networks', 4, '4', 'CORE', 'Network protocols, architecture, and security.', 50, 'ACTIVE', 3, 8),
('AIML101', 'Deep Learning', 3, '5', 'ELECTIVE', 'Neural networks, CNNs, and RNNs.', 35, 'ACTIVE', 3, 9),
('AIML201', 'Natural Language Processing', 3, '6', 'ELECTIVE', 'Text processing, embeddings, and language models.', 35, 'ACTIVE', 3, 9);

-- COURSES (College 4 - departments 10..11)
INSERT INTO courses (course_code, course_name, credit_hours, semester, course_type, description, max_seats, status, college_id, department_id) VALUES
('GMED101', 'Human Anatomy', 5, '1', 'CORE', 'Comprehensive study of human body systems.', 80, 'ACTIVE', 4, 10),
('GMED201', 'Physiology', 5, '2', 'CORE', 'Functional study of human organ systems.', 80, 'ACTIVE', 4, 10),
('SURG101', 'General Surgery Principles', 4, '5', 'CORE', 'Surgical techniques and pre/post-operative care.', 40, 'ACTIVE', 4, 11);

-- ---------------------------------------------------------------------
-- FACULTY (sample across colleges)
-- ---------------------------------------------------------------------
INSERT INTO faculties (faculty_code, first_name, last_name, email, phone, designation, qualification, specialization, joining_date, experience_years, gender, status, salary, college_id, department_id) VALUES
('GIT-F001', 'Neha', 'Sharma', 'neha.sharma@greenfieldtech.edu', '+91-9876500001', 'Professor', 'Ph.D Computer Science', 'Artificial Intelligence', '2008-07-01', 16, 'FEMALE', 'ACTIVE', 145000, 1, 1),
('GIT-F002', 'Rohit', 'Verma', 'rohit.verma@greenfieldtech.edu', '+91-9876500002', 'Associate Professor', 'Ph.D Computer Science', 'Databases', '2012-08-15', 12, 'MALE', 'ACTIVE', 110000, 1, 1),
('GIT-F003', 'Vikram', 'Singh', 'vikram.singh@greenfieldtech.edu', '+91-9876500003', 'Professor', 'Ph.D Electronics', 'VLSI Design', '2005-06-10', 19, 'MALE', 'ACTIVE', 150000, 1, 2),
('GIT-F004', 'Arjun', 'Nair', 'arjun.nair@greenfieldtech.edu', '+91-9876500004', 'Professor', 'Ph.D Mechanical Engineering', 'Thermal Systems', '2003-01-20', 21, 'MALE', 'ACTIVE', 155000, 1, 3),
('GIT-F005', 'Priya', 'Menon', 'priya.menon@greenfieldtech.edu', '+91-9876500005', 'Assistant Professor', 'M.Tech Civil Engineering', 'Structural Engineering', '2015-09-01', 9, 'FEMALE', 'ACTIVE', 95000, 1, 4),
('RNU-F001', 'Karthik', 'Rao', 'karthik.rao@riversidenu.edu', '+91-9876500006', 'Professor', 'Ph.D Management', 'Strategic Management', '2001-04-12', 23, 'MALE', 'ACTIVE', 160000, 2, 5),
('RNU-F002', 'Lakshmi', 'Iyer', 'lakshmi.iyer@riversidenu.edu', '+91-9876500007', 'Associate Professor', 'Ph.D Economics', 'Econometrics', '2010-03-05', 14, 'FEMALE', 'ACTIVE', 120000, 2, 6),
('RNU-F003', 'Meera', 'Pillai', 'meera.pillai@riversidenu.edu', '+91-9876500008', 'Assistant Professor', 'Ph.D Psychology', 'Clinical Psychology', '2017-07-18', 7, 'FEMALE', 'ACTIVE', 90000, 2, 7),
('SCT-F001', 'Suresh', 'Babu', 'suresh.babu@sunrisetech.edu', '+91-9876500009', 'Professor', 'Ph.D Information Technology', 'Cloud Computing', '2009-05-22', 15, 'MALE', 'ACTIVE', 140000, 3, 8),
('SCT-F002', 'Divya', 'Krishnan', 'divya.krishnan@sunrisetech.edu', '+91-9876500010', 'Associate Professor', 'Ph.D AI & ML', 'Deep Learning', '2018-01-15', 6, 'FEMALE', 'ACTIVE', 115000, 3, 9),
('MMC-F001', 'Ramesh', 'Iyer', 'ramesh.iyer@meridianmed.edu', '+91-9876500011', 'Professor', 'MD General Medicine', 'Internal Medicine', '1995-02-01', 29, 'MALE', 'ACTIVE', 200000, 4, 10),
('MMC-F002', 'Anitha', 'Krishnan', 'anitha.krishnan@meridianmed.edu', '+91-9876500012', 'Professor', 'MS Surgery', 'General Surgery', '1998-06-15', 26, 'FEMALE', 'ACTIVE', 195000, 4, 11);

-- ---------------------------------------------------------------------
-- STUDENTS (sample across colleges)
-- ---------------------------------------------------------------------
INSERT INTO students (roll_number, first_name, last_name, email, phone, date_of_birth, gender, address, admission_date, current_semester, current_year, status, guardian_name, guardian_phone, college_id, department_id) VALUES
('GIT-CSE-2023-001', 'Aarav', 'Joshi', 'aarav.joshi@student.greenfieldtech.edu', '+91-9000000001', '2004-03-12', 'MALE', '14 MG Road, Pune', '2023-07-01', 3, 2, 'ACTIVE', 'Mahesh Joshi', '+91-9000100001', 1, 1),
('GIT-CSE-2023-002', 'Ishita', 'Deshpande', 'ishita.deshpande@student.greenfieldtech.edu', '+91-9000000002', '2004-06-25', 'FEMALE', '22 FC Road, Pune', '2023-07-01', 3, 2, 'ACTIVE', 'Sunil Deshpande', '+91-9000100002', 1, 1),
('GIT-CSE-2022-003', 'Kabir', 'Patil', 'kabir.patil@student.greenfieldtech.edu', '+91-9000000003', '2003-11-02', 'MALE', '9 Karve Nagar, Pune', '2022-07-01', 5, 3, 'ACTIVE', 'Rajesh Patil', '+91-9000100003', 1, 1),
('GIT-ECE-2023-004', 'Sanya', 'Kulkarni', 'sanya.kulkarni@student.greenfieldtech.edu', '+91-9000000004', '2004-01-18', 'FEMALE', '5 Aundh, Pune', '2023-07-01', 3, 2, 'ACTIVE', 'Anil Kulkarni', '+91-9000100004', 1, 2),
('GIT-MECH-2022-005', 'Reyansh', 'Pawar', 'reyansh.pawar@student.greenfieldtech.edu', '+91-9000000005', '2003-09-09', 'MALE', '18 Hadapsar, Pune', '2022-07-01', 5, 3, 'ACTIVE', 'Suresh Pawar', '+91-9000100005', 1, 3),
('GIT-CIVIL-2023-006', 'Diya', 'Shinde', 'diya.shinde@student.greenfieldtech.edu', '+91-9000000006', '2004-04-30', 'FEMALE', '3 Kothrud, Pune', '2023-07-01', 3, 2, 'ACTIVE', 'Vijay Shinde', '+91-9000100006', 1, 4),
('RNU-BBA-2023-001', 'Aditya', 'Hegde', 'aditya.hegde@student.riversidenu.edu', '+91-9000000007', '2004-02-14', 'MALE', '10 Indiranagar, Bengaluru', '2023-06-15', 3, 2, 'ACTIVE', 'Ravi Hegde', '+91-9000100007', 2, 5),
('RNU-ECO-2022-002', 'Ananya', 'Shetty', 'ananya.shetty@student.riversidenu.edu', '+91-9000000008', '2003-12-05', 'FEMALE', '7 Koramangala, Bengaluru', '2022-06-15', 5, 3, 'ACTIVE', 'Suresh Shetty', '+91-9000100008', 2, 6),
('RNU-PSY-2023-003', 'Vihaan', 'Bhat', 'vihaan.bhat@student.riversidenu.edu', '+91-9000000009', '2004-07-22', 'MALE', '15 Jayanagar, Bengaluru', '2023-06-15', 3, 2, 'ACTIVE', 'Prakash Bhat', '+91-9000100009', 2, 7),
('SCT-IT-2023-001', 'Myra', 'Reddy', 'myra.reddy@student.sunrisetech.edu', '+91-9000000010', '2004-05-19', 'FEMALE', '2 Banjara Hills, Hyderabad', '2023-07-10', 3, 2, 'ACTIVE', 'Kiran Reddy', '+91-9000100010', 3, 8),
('SCT-AIML-2023-002', 'Vivaan', 'Rao', 'vivaan.rao@student.sunrisetech.edu', '+91-9000000011', '2004-08-08', 'MALE', '11 Gachibowli, Hyderabad', '2023-07-10', 3, 2, 'ACTIVE', 'Mohan Rao', '+91-9000100011', 3, 9),
('SCT-AIML-2022-003', 'Anika', 'Naidu', 'anika.naidu@student.sunrisetech.edu', '+91-9000000012', '2003-10-27', 'FEMALE', '6 Madhapur, Hyderabad', '2022-07-10', 5, 3, 'ACTIVE', 'Srinivas Naidu', '+91-9000100012', 3, 9),
('MMC-GMED-2023-001', 'Arnav', 'Subramaniam', 'arnav.subramaniam@student.meridianmed.edu', '+91-9000000013', '2004-09-15', 'MALE', '20 T Nagar, Chennai', '2023-08-01', 1, 1, 'ACTIVE', 'Krishnan Subramaniam', '+91-9000100013', 4, 10),
('MMC-SURG-2021-002', 'Tara', 'Venkatesh', 'tara.venkatesh@student.meridianmed.edu', '+91-9000000014', '2002-03-03', 'FEMALE', '4 Adyar, Chennai', '2021-08-01', 9, 5, 'ACTIVE', 'Mohan Venkatesh', '+91-9000100014', 4, 11);

-- ---------------------------------------------------------------------
-- STUDENT_COURSES (enrollments) — link a subset of students to courses
-- ---------------------------------------------------------------------
INSERT INTO student_courses (student_id, course_id) VALUES
(1, 1), (1, 2), (1, 3),
(2, 1), (2, 2),
(3, 1), (3, 4),
(4, 5), (4, 6),
(5, 7), (5, 8),
(6, 9), (6, 10),
(7, 11), (7, 12),
(8, 13), (8, 14),
(9, 15),
(10, 16), (10, 17),
(11, 18), (11, 19),
(12, 18),
(13, 21),
(14, 22);

-- ---------------------------------------------------------------------
-- FACULTY_COURSES (teaching assignments)
-- ---------------------------------------------------------------------
INSERT INTO faculty_courses (faculty_id, course_id) VALUES
(1, 1), (1, 4),
(2, 2),
(3, 5), (3, 6),
(4, 7), (4, 8),
(5, 9), (5, 10),
(6, 11), (6, 12),
(7, 13), (7, 14),
(8, 15),
(9, 16), (9, 17),
(10, 18), (10, 19),
(11, 21), (11, 22),
(12, 22);

-- ---------------------------------------------------------------------
-- ATTENDANCE (sample records over the last few months)
-- ---------------------------------------------------------------------
INSERT INTO attendance (student_id, course_id, attendance_date, status, remarks) VALUES
(1, 1, '2026-04-02', 'PRESENT', NULL),
(1, 1, '2026-04-09', 'PRESENT', NULL),
(1, 1, '2026-04-16', 'ABSENT', 'Medical leave'),
(1, 1, '2026-04-23', 'PRESENT', NULL),
(1, 1, '2026-05-02', 'PRESENT', NULL),
(2, 1, '2026-04-02', 'PRESENT', NULL),
(2, 1, '2026-04-09', 'PRESENT', NULL),
(2, 1, '2026-04-16', 'PRESENT', NULL),
(2, 1, '2026-04-23', 'LATE', 'Arrived 10 minutes late'),
(3, 1, '2026-04-02', 'PRESENT', NULL),
(3, 4, '2026-04-03', 'ABSENT', NULL),
(4, 5, '2026-04-02', 'PRESENT', NULL),
(4, 5, '2026-04-09', 'PRESENT', NULL),
(5, 7, '2026-04-02', 'PRESENT', NULL),
(5, 7, '2026-04-09', 'ABSENT', NULL),
(6, 9, '2026-04-02', 'PRESENT', NULL),
(7, 11, '2026-04-05', 'PRESENT', NULL),
(7, 11, '2026-04-12', 'PRESENT', NULL),
(8, 13, '2026-04-05', 'PRESENT', NULL),
(8, 13, '2026-04-12', 'EXCUSED', 'University event'),
(9, 15, '2026-04-05', 'PRESENT', NULL),
(10, 16, '2026-04-06', 'PRESENT', NULL),
(10, 16, '2026-04-13', 'PRESENT', NULL),
(11, 18, '2026-04-06', 'PRESENT', NULL),
(11, 18, '2026-04-13', 'ABSENT', NULL),
(12, 18, '2026-04-06', 'PRESENT', NULL),
(13, 21, '2026-04-10', 'PRESENT', NULL),
(14, 22, '2026-04-10', 'PRESENT', NULL);

-- ---------------------------------------------------------------------
-- RESULTS (sample academic performance records)
-- ---------------------------------------------------------------------
INSERT INTO results (student_id, course_id, semester, marks_obtained, max_marks, grade, grade_point, status, exam_type) VALUES
(1, 1, '3', 88, 100, 'A', 9.0, 'PASS', 'FINAL'),
(1, 2, '3', 76, 100, 'B+', 8.0, 'PASS', 'FINAL'),
(2, 1, '3', 92, 100, 'A+', 10.0, 'PASS', 'FINAL'),
(2, 2, '3', 81, 100, 'A', 9.0, 'PASS', 'FINAL'),
(3, 1, '5', 65, 100, 'B', 7.0, 'PASS', 'FINAL'),
(3, 4, '5', 58, 100, 'C', 6.0, 'PASS', 'FINAL'),
(4, 5, '3', 71, 100, 'B+', 8.0, 'PASS', 'FINAL'),
(4, 6, '3', 35, 100, 'F', 0.0, 'FAIL', 'FINAL'),
(5, 7, '5', 84, 100, 'A', 9.0, 'PASS', 'FINAL'),
(5, 8, '5', 79, 100, 'B+', 8.0, 'PASS', 'FINAL'),
(6, 9, '3', 90, 100, 'A+', 10.0, 'PASS', 'FINAL'),
(6, 10, '3', 68, 100, 'B', 7.0, 'PASS', 'FINAL'),
(7, 11, '3', 73, 100, 'B+', 8.0, 'PASS', 'FINAL'),
(7, 12, '3', 60, 100, 'B', 7.0, 'PASS', 'FINAL'),
(8, 13, '5', 95, 100, 'A+', 10.0, 'PASS', 'FINAL'),
(8, 14, '5', 88, 100, 'A', 9.0, 'PASS', 'FINAL'),
(9, 15, '3', 55, 100, 'C', 6.0, 'PASS', 'FINAL'),
(10, 16, '3', 80, 100, 'A', 9.0, 'PASS', 'FINAL'),
(10, 17, '3', 72, 100, 'B+', 8.0, 'PASS', 'FINAL'),
(11, 18, '5', 91, 100, 'A+', 10.0, 'PASS', 'FINAL'),
(11, 19, '5', 38, 100, 'F', 0.0, 'FAIL', 'FINAL'),
(12, 18, '5', 85, 100, 'A', 9.0, 'PASS', 'FINAL'),
(13, 21, '1', 78, 100, 'B+', 8.0, 'PASS', 'FINAL'),
(14, 22, '9', 89, 100, 'A', 9.0, 'PASS', 'FINAL');

-- ---------------------------------------------------------------------
-- Reset sequences to be consistent with inserted IDs
-- ---------------------------------------------------------------------
SELECT setval(pg_get_serial_sequence('colleges', 'id'), (SELECT MAX(id) FROM colleges));
SELECT setval(pg_get_serial_sequence('departments', 'id'), (SELECT MAX(id) FROM departments));
SELECT setval(pg_get_serial_sequence('students', 'id'), (SELECT MAX(id) FROM students));
SELECT setval(pg_get_serial_sequence('faculties', 'id'), (SELECT MAX(id) FROM faculties));
SELECT setval(pg_get_serial_sequence('courses', 'id'), (SELECT MAX(id) FROM courses));
SELECT setval(pg_get_serial_sequence('attendance', 'id'), (SELECT MAX(id) FROM attendance));
SELECT setval(pg_get_serial_sequence('results', 'id'), (SELECT MAX(id) FROM results));
