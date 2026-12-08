-- =============================================================================
-- UniSphere - Évolution de la base de données V2 (Périmètre complet)
-- Préserve intégralement schema.sql et les données existantes.
-- =============================================================================

USE unisphere_db;

-- -----------------------------------------------------------------------------
-- 1. Module UniCommunity (Entraide, Q&A et votes étudiants)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS community_posts (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(180) NOT NULL,
    content     TEXT         NOT NULL,
    category    ENUM('QUESTION', 'ENTRAIDE', 'PROJET', 'CONSEIL') NOT NULL DEFAULT 'QUESTION',
    subject     VARCHAR(100) NOT NULL,
    author_id   INT          NOT NULL,
    resolved    BOOLEAN      NOT NULL DEFAULT FALSE,
    votes_count INT          NOT NULL DEFAULT 0,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_posts_author
        FOREIGN KEY (author_id) REFERENCES students(id)
        ON DELETE CASCADE,
    INDEX idx_posts_category (category),
    INDEX idx_posts_subject (subject)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS community_replies (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    post_id    INT       NOT NULL,
    content    TEXT      NOT NULL,
    author_id  INT       NOT NULL,
    accepted   BOOLEAN   NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_replies_post
        FOREIGN KEY (post_id) REFERENCES community_posts(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_replies_author
        FOREIGN KEY (author_id) REFERENCES students(id)
        ON DELETE CASCADE,
    INDEX idx_replies_post (post_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS community_votes (
    post_id    INT       NOT NULL,
    student_id INT       NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (post_id, student_id),
    CONSTRAINT fk_votes_post
        FOREIGN KEY (post_id) REFERENCES community_posts(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_votes_student
        FOREIGN KEY (student_id) REFERENCES students(id)
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- 2. Module UniCampus (Annonces, services universitaires et événements)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS campus_announcements (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    title        VARCHAR(180) NOT NULL,
    content      TEXT         NOT NULL,
    category     ENUM('ACADEMIQUE', 'BOURSE', 'EXAMEN', 'VIE_ETUDIANTE') NOT NULL DEFAULT 'ACADEMIQUE',
    published_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS campus_services (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(150) NOT NULL,
    category      VARCHAR(80)  NOT NULL,
    location      VARCHAR(150) NOT NULL,
    hours         VARCHAR(120) NOT NULL,
    contact_email VARCHAR(150) NOT NULL,
    description   TEXT         NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS campus_events (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(180) NOT NULL,
    event_date  DATETIME     NOT NULL,
    location    VARCHAR(150) NOT NULL,
    category    VARCHAR(80)  NOT NULL,
    capacity    INT          NOT NULL DEFAULT 50,
    description TEXT         NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS campus_event_registrations (
    event_id      INT       NOT NULL,
    student_id    INT       NOT NULL,
    registered_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (event_id, student_id),
    CONSTRAINT fk_reg_event
        FOREIGN KEY (event_id) REFERENCES campus_events(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_reg_student
        FOREIGN KEY (student_id) REFERENCES students(id)
        ON DELETE CASCADE
) ENGINE=InnoDB;
