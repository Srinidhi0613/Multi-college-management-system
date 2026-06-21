-- =====================================================================
-- 01_schema.sql
-- Multi-College Management System - PostgreSQL Schema
--
-- Run after connecting to the college_management_db database:
--   psql -U college_admin -d college_management_db -f 01_schema.sql
--
-- NOTE: If you run the Spring Boot app with spring.jpa.hibernate.ddl-auto=
-- update/create on a fresh database, Hibernate will generate an equivalent
-- schema automatically. This script is provided for explicit, reviewable,
-- production-style DDL and to seed sample data deterministically.
-- =====================================================================

-- ---------------------------------------------------------------------
-- Extensions
-- ---------------------------------------------------------------------
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ---------------------------------------------------------------------
-- Drop tables in dependency-safe order (for repeatable local setup only)
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS results CASCADE;
DROP TABLE IF EXISTS attendance CASCADE;
DROP TABLE IF EXISTS student_courses CASCADE;
DROP TABLE IF EXISTS faculty_courses CASCADE;
DROP TABLE IF EXISTS courses CASCADE;
DROP TABLE IF EXISTS faculties CASCADE;
DROP TABLE IF EXISTS students CASCADE;
DROP TABLE IF EXISTS departments CASCADE;
DROP TABLE IF EXISTS colleges CASCADE;

-- =====================================================================
-- COLLEGES
-- =====================================================================
CREATE TABLE colleges (
    id                BIGSERIAL PRIMARY KEY,
    college_code      VARCHAR(20)  NOT NULL,
    name              VARCHAR(150) NOT NULL,
    address           VARCHAR(255),
    city              VARCHAR(100),
    state             VARCHAR(100),
    pincode           VARCHAR(10),
    country           VARCHAR(100),
    email             VARCHAR(120),
    phone             VARCHAR(20),
    website           VARCHAR(255),
    established_date  DATE,
    principal_name    VARCHAR(120),
    status            VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE',
    accreditation     VARCHAR(50),
    logo_url          VARCHAR(500),
    created_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_college_code UNIQUE (college_code),
    CONSTRAINT uq_college_email UNIQUE (email),
    CONSTRAINT chk_college_status CHECK (status IN ('ACTIVE', 'INACTIVE'))
);

CREATE INDEX idx_college_code ON colleges (college_code);
CREATE INDEX idx_college_name ON colleges (name);
CREATE INDEX idx_college_status ON colleges (status);

-- =====================================================================
-- DEPARTMENTS
-- =====================================================================
CREATE TABLE departments (
    id                 BIGSERIAL PRIMARY KEY,
    department_code    VARCHAR(20)  NOT NULL,
    name               VARCHAR(120) NOT NULL,
    hod_name           VARCHAR(120),
    description        VARCHAR(500),
    established_year   INTEGER,
    college_id         BIGINT       NOT NULL,
    created_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_department_college FOREIGN KEY (college_id) REFERENCES colleges (id) ON DELETE CASCADE,
    CONSTRAINT uq_department_code_college UNIQUE (department_code, college_id)
);

CREATE INDEX idx_department_code ON departments (department_code);
CREATE INDEX idx_department_college ON departments (college_id);

-- =====================================================================
-- STUDENTS
-- =====================================================================
CREATE TABLE students (
    id                 BIGSERIAL PRIMARY KEY,
    roll_number        VARCHAR(30)  NOT NULL,
    first_name         VARCHAR(80)  NOT NULL,
    last_name          VARCHAR(80)  NOT NULL,
    email              VARCHAR(120) NOT NULL,
    phone              VARCHAR(20),
    date_of_birth      DATE,
    gender             VARCHAR(20)  NOT NULL DEFAULT 'OTHER',
    address            VARCHAR(255),
    admission_date     DATE,
    current_semester   INTEGER,
    current_year       INTEGER,
    status             VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE',
    guardian_name      VARCHAR(120),
    guardian_phone     VARCHAR(20),
    college_id         BIGINT       NOT NULL,
    department_id      BIGINT       NOT NULL,
    created_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_student_roll_number UNIQUE (roll_number),
    CONSTRAINT uq_student_email UNIQUE (email),
    CONSTRAINT fk_student_college FOREIGN KEY (college_id) REFERENCES colleges (id) ON DELETE CASCADE,
    CONSTRAINT fk_student_department FOREIGN KEY (department_id) REFERENCES departments (id) ON DELETE RESTRICT,
    CONSTRAINT chk_student_gender CHECK (gender IN ('MALE', 'FEMALE', 'OTHER')),
    CONSTRAINT chk_student_status CHECK (status IN ('ACTIVE', 'GRADUATED', 'DROPPED', 'SUSPENDED'))
);

CREATE INDEX idx_student_roll_number ON students (roll_number);
CREATE INDEX idx_student_college ON students (college_id);
CREATE INDEX idx_student_department ON students (department_id);
CREATE INDEX idx_student_email ON students (email);
CREATE INDEX idx_student_status ON students (status);

-- =====================================================================
-- FACULTIES
-- =====================================================================
CREATE TABLE faculties (
    id                 BIGSERIAL PRIMARY KEY,
    faculty_code       VARCHAR(20)  NOT NULL,
    first_name         VARCHAR(80)  NOT NULL,
    last_name          VARCHAR(80)  NOT NULL,
    email              VARCHAR(120) NOT NULL,
    phone              VARCHAR(20),
    designation        VARCHAR(100),
    qualification      VARCHAR(150),
    specialization     VARCHAR(200),
    joining_date       DATE,
    experience_years   INTEGER,
    gender             VARCHAR(20)  NOT NULL DEFAULT 'OTHER',
    status             VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE',
    salary             DOUBLE PRECISION,
    college_id         BIGINT       NOT NULL,
    department_id      BIGINT       NOT NULL,
    created_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_faculty_code UNIQUE (faculty_code),
    CONSTRAINT uq_faculty_email UNIQUE (email),
    CONSTRAINT fk_faculty_college FOREIGN KEY (college_id) REFERENCES colleges (id) ON DELETE CASCADE,
    CONSTRAINT fk_faculty_department FOREIGN KEY (department_id) REFERENCES departments (id) ON DELETE RESTRICT,
    CONSTRAINT chk_faculty_status CHECK (status IN ('ACTIVE', 'ON_LEAVE', 'RESIGNED'))
);

CREATE INDEX idx_faculty_code ON faculties (faculty_code);
CREATE INDEX idx_faculty_college ON faculties (college_id);
CREATE INDEX idx_faculty_department ON faculties (department_id);

-- =====================================================================
-- COURSES
-- =====================================================================
CREATE TABLE courses (
    id                 BIGSERIAL PRIMARY KEY,
    course_code        VARCHAR(20)  NOT NULL,
    course_name        VARCHAR(150) NOT NULL,
    credit_hours       INTEGER,
    semester           VARCHAR(20)  NOT NULL DEFAULT '1',
    course_type        VARCHAR(30)  NOT NULL DEFAULT 'CORE',
    description        VARCHAR(500),
    max_seats          INTEGER,
    status             VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE',
    college_id         BIGINT       NOT NULL,
    department_id      BIGINT       NOT NULL,
    created_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_course_college FOREIGN KEY (college_id) REFERENCES colleges (id) ON DELETE CASCADE,
    CONSTRAINT fk_course_department FOREIGN KEY (department_id) REFERENCES departments (id) ON DELETE RESTRICT,
    CONSTRAINT uq_course_code_college UNIQUE (course_code, college_id),
    CONSTRAINT chk_course_type CHECK (course_type IN ('CORE', 'ELECTIVE', 'LAB'))
);

CREATE INDEX idx_course_code ON courses (course_code);
CREATE INDEX idx_course_college ON courses (college_id);
CREATE INDEX idx_course_department ON courses (department_id);

-- =====================================================================
-- STUDENT_COURSES (many-to-many)
-- =====================================================================
CREATE TABLE student_courses (
    student_id  BIGINT NOT NULL,
    course_id   BIGINT NOT NULL,
    PRIMARY KEY (student_id, course_id),
    CONSTRAINT fk_student_courses_student FOREIGN KEY (student_id) REFERENCES students (id) ON DELETE CASCADE,
    CONSTRAINT fk_student_courses_course FOREIGN KEY (course_id) REFERENCES courses (id) ON DELETE CASCADE
);

CREATE INDEX idx_student_courses_student ON student_courses (student_id);
CREATE INDEX idx_student_courses_course ON student_courses (course_id);

-- =====================================================================
-- FACULTY_COURSES (many-to-many)
-- =====================================================================
CREATE TABLE faculty_courses (
    faculty_id  BIGINT NOT NULL,
    course_id   BIGINT NOT NULL,
    PRIMARY KEY (faculty_id, course_id),
    CONSTRAINT fk_faculty_courses_faculty FOREIGN KEY (faculty_id) REFERENCES faculties (id) ON DELETE CASCADE,
    CONSTRAINT fk_faculty_courses_course FOREIGN KEY (course_id) REFERENCES courses (id) ON DELETE CASCADE
);

CREATE INDEX idx_faculty_courses_faculty ON faculty_courses (faculty_id);
CREATE INDEX idx_faculty_courses_course ON faculty_courses (course_id);

-- =====================================================================
-- ATTENDANCE
-- =====================================================================
CREATE TABLE attendance (
    id                 BIGSERIAL PRIMARY KEY,
    student_id         BIGINT      NOT NULL,
    course_id          BIGINT      NOT NULL,
    attendance_date    DATE        NOT NULL,
    status             VARCHAR(20) NOT NULL DEFAULT 'PRESENT',
    remarks            VARCHAR(255),
    created_at         TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_attendance_student FOREIGN KEY (student_id) REFERENCES students (id) ON DELETE CASCADE,
    CONSTRAINT fk_attendance_course FOREIGN KEY (course_id) REFERENCES courses (id) ON DELETE CASCADE,
    CONSTRAINT uq_attendance_student_course_date UNIQUE (student_id, course_id, attendance_date),
    CONSTRAINT chk_attendance_status CHECK (status IN ('PRESENT', 'ABSENT', 'LATE', 'EXCUSED'))
);

CREATE INDEX idx_attendance_student ON attendance (student_id);
CREATE INDEX idx_attendance_course ON attendance (course_id);
CREATE INDEX idx_attendance_date ON attendance (attendance_date);

-- =====================================================================
-- RESULTS
-- =====================================================================
CREATE TABLE results (
    id                 BIGSERIAL PRIMARY KEY,
    student_id         BIGINT       NOT NULL,
    course_id          BIGINT       NOT NULL,
    semester           VARCHAR(20)  NOT NULL,
    marks_obtained     DOUBLE PRECISION,
    max_marks          DOUBLE PRECISION NOT NULL DEFAULT 100.0,
    grade              VARCHAR(5),
    grade_point        DOUBLE PRECISION,
    status             VARCHAR(20)  NOT NULL DEFAULT 'PASS',
    exam_type          VARCHAR(30)  NOT NULL DEFAULT 'FINAL',
    created_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_result_student FOREIGN KEY (student_id) REFERENCES students (id) ON DELETE CASCADE,
    CONSTRAINT fk_result_course FOREIGN KEY (course_id) REFERENCES courses (id) ON DELETE CASCADE,
    CONSTRAINT uq_result_student_course_semester UNIQUE (student_id, course_id, semester),
    CONSTRAINT chk_result_status CHECK (status IN ('PASS', 'FAIL', 'WITHHELD'))
);

CREATE INDEX idx_result_student ON results (student_id);
CREATE INDEX idx_result_course ON results (course_id);

-- =====================================================================
-- Trigger function to auto-update updated_at on row modification
-- (Hibernate also manages this via @LastModifiedDate; this trigger
--  provides a safety net for direct SQL writes outside the app.)
-- =====================================================================
CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_colleges_updated_at BEFORE UPDATE ON colleges FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_departments_updated_at BEFORE UPDATE ON departments FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_students_updated_at BEFORE UPDATE ON students FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_faculties_updated_at BEFORE UPDATE ON faculties FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_courses_updated_at BEFORE UPDATE ON courses FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_attendance_updated_at BEFORE UPDATE ON attendance FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_results_updated_at BEFORE UPDATE ON results FOR EACH ROW EXECUTE FUNCTION set_updated_at();
