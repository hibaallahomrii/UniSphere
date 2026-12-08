-- =============================================================================
-- UniSphere - Script de création de la base de données (MySQL 8.4)
-- Slogan : "One Platform. Every Student Need."
-- Phase 1 : Socle MVP (UniStudent, UniStudy, UniResources, UniCareer)
-- =============================================================================

CREATE DATABASE IF NOT EXISTS unisphere_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE unisphere_db;

-- -----------------------------------------------------------------------------
-- 1. Module UniStudent (exposé en SOAP)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS students (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    matricule       VARCHAR(30)  NOT NULL UNIQUE,
    first_name      VARCHAR(80)  NOT NULL,
    last_name       VARCHAR(80)  NOT NULL,
    email           VARCHAR(150) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    major           VARCHAR(100) NOT NULL,
    academic_level  VARCHAR(30)  NOT NULL, -- Ex: L1, L2, L3, M1, M2, ING1, ING2, ING3
    semester        INT          NOT NULL DEFAULT 1,
    role            ENUM('STUDENT', 'ADMIN') NOT NULL DEFAULT 'STUDENT',
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_students_major (major),
    INDEX idx_students_level (academic_level)
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 2. Module UniStudy (exposé en REST)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS courses (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    code        VARCHAR(30)  NOT NULL,
    title       VARCHAR(150) NOT NULL,
    semester    INT          NOT NULL,
    credits     INT          NOT NULL DEFAULT 3,
    student_id  INT          NOT NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_courses_student
        FOREIGN KEY (student_id) REFERENCES students(id)
        ON DELETE CASCADE,
    INDEX idx_courses_student (student_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS study_tasks (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(150) NOT NULL,
    description TEXT,
    due_date    DATE,
    priority    ENUM('LOW', 'MEDIUM', 'HIGH') NOT NULL DEFAULT 'MEDIUM',
    status      ENUM('TODO', 'IN_PROGRESS', 'DONE') NOT NULL DEFAULT 'TODO',
    course_id   INT NULL,
    student_id  INT NOT NULL,
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_tasks_course
        FOREIGN KEY (course_id) REFERENCES courses(id)
        ON DELETE SET NULL,
    CONSTRAINT fk_tasks_student
        FOREIGN KEY (student_id) REFERENCES students(id)
        ON DELETE CASCADE,
    INDEX idx_tasks_student_status (student_id, status),
    INDEX idx_tasks_due_date (due_date)
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 3. Module UniResources (exposé en REST + XML/XSD/XPath)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS resources (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    title          VARCHAR(180) NOT NULL,
    description    TEXT,
    resource_type  ENUM('COURS', 'TD', 'TP', 'EXAMEN', 'RESUME') NOT NULL,
    subject        VARCHAR(100) NOT NULL,
    semester       INT          NOT NULL,
    resource_url   VARCHAR(500) NOT NULL,
    xml_metadata   TEXT,
    author_id      INT          NOT NULL,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_resources_author
        FOREIGN KEY (author_id) REFERENCES students(id)
        ON DELETE CASCADE,
    INDEX idx_resources_subject_type (subject, resource_type),
    INDEX idx_resources_semester (semester)
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 4. Module UniCareer (exposé en REST + appel SOAP vers UniStudent)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS internship_offers (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    title           VARCHAR(180) NOT NULL,
    company_name    VARCHAR(150) NOT NULL,
    offer_type      ENUM('STAGE', 'PFE') NOT NULL,
    location        VARCHAR(120) NOT NULL,
    description     TEXT         NOT NULL,
    required_level  VARCHAR(30)  NOT NULL,
    deadline        DATE         NOT NULL,
    status          ENUM('OPEN', 'CLOSED') NOT NULL DEFAULT 'OPEN',
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_offers_type_status (offer_type, status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS applications (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    student_id       INT NOT NULL,
    offer_id         INT NOT NULL,
    status           ENUM('PENDING', 'VALIDATED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    motivation_note  TEXT,
    applied_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_applications_student
        FOREIGN KEY (student_id) REFERENCES students(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_applications_offer
        FOREIGN KEY (offer_id) REFERENCES internship_offers(id)
        ON DELETE CASCADE,
    CONSTRAINT uk_student_offer UNIQUE (student_id, offer_id)
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- Extensions futures (V2 - hors MVP) :
--   * UniConnect : tables help_posts, help_replies
--   * UniCampus  : tables campus_announcements, campus_services
--   * UniSmart   : tables recommendations_log (ou microservice dédié)
-- -----------------------------------------------------------------------------
