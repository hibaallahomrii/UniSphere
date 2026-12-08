-- =============================================================================
-- UniSphere - Évolution de la base de données V3 (Refonte SaaS, UniSkills, UniCareer)
-- Strictement additive et idempotente : préserve schema.sql, migration_v2_full.sql
-- et toutes les données existantes. Compatible MySQL 8.4.
-- =============================================================================

USE unisphere_db;

-- -----------------------------------------------------------------------------
-- 1. Nouveau module UniSkills : Échange de compétences entre étudiants
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS student_skills (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    student_id        INT          NOT NULL,
    skill_name        VARCHAR(120) NOT NULL,
    category          ENUM('INFORMATIQUE', 'CREATIVITE', 'LANGUES', 'ACADEMIQUE', 'PERSONNEL') NOT NULL DEFAULT 'INFORMATIQUE',
    direction         ENUM('OFFER', 'WANT') NOT NULL DEFAULT 'OFFER',
    proficiency_level ENUM('BEGINNER', 'INTERMEDIATE', 'ADVANCED') NOT NULL DEFAULT 'INTERMEDIATE',
    availability      VARCHAR(120) NOT NULL DEFAULT 'Flexible en semaine',
    description       TEXT,
    created_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_skills_student
        FOREIGN KEY (student_id) REFERENCES students(id)
        ON DELETE CASCADE,
    INDEX idx_skills_category_dir (category, direction),
    INDEX idx_skills_student (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS skill_exchanges (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    requester_id      INT          NOT NULL,
    provider_id       INT          NOT NULL,
    offered_skill     VARCHAR(120) NOT NULL,
    requested_skill   VARCHAR(120) NOT NULL,
    message           TEXT         NOT NULL,
    proposed_schedule VARCHAR(140) DEFAULT 'À convenir ensemble',
    status            ENUM('PENDING', 'ACCEPTED', 'REJECTED', 'CANCELLED', 'COMPLETED') NOT NULL DEFAULT 'PENDING',
    rating            TINYINT      NULL,
    review            TEXT         NULL,
    created_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_exchange_requester
        FOREIGN KEY (requester_id) REFERENCES students(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_exchange_provider
        FOREIGN KEY (provider_id) REFERENCES students(id)
        ON DELETE CASCADE,
    INDEX idx_exchange_requester (requester_id, status),
    INDEX idx_exchange_provider (provider_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 2. Enrichissement non destructif de internship_offers (UniCareer)
--    Conserve offer_type ('STAGE', 'PFE') et ajoute les facettes détaillées.
-- -----------------------------------------------------------------------------
SET @col_offer_category = (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'internship_offers' AND COLUMN_NAME = 'offer_category'
);
SET @sql_stmt = IF(@col_offer_category = 0,
    'ALTER TABLE internship_offers ADD COLUMN offer_category VARCHAR(40) NOT NULL DEFAULT ''PFE'' AFTER offer_type',
    'SELECT 1');
PREPARE s1 FROM @sql_stmt; EXECUTE s1; DEALLOCATE PREPARE s1;

SET @col_domain = (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'internship_offers' AND COLUMN_NAME = 'domain'
);
SET @sql_stmt = IF(@col_domain = 0,
    'ALTER TABLE internship_offers ADD COLUMN domain VARCHAR(100) NOT NULL DEFAULT ''Génie Logiciel'' AFTER offer_category',
    'SELECT 1');
PREPARE s2 FROM @sql_stmt; EXECUTE s2; DEALLOCATE PREPARE s2;

SET @col_city = (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'internship_offers' AND COLUMN_NAME = 'city'
);
SET @sql_stmt = IF(@col_city = 0,
    'ALTER TABLE internship_offers ADD COLUMN city VARCHAR(100) NOT NULL DEFAULT ''Tunis'' AFTER location',
    'SELECT 1');
PREPARE s3 FROM @sql_stmt; EXECUTE s3; DEALLOCATE PREPARE s3;

SET @col_duration = (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'internship_offers' AND COLUMN_NAME = 'duration_label'
);
SET @sql_stmt = IF(@col_duration = 0,
    'ALTER TABLE internship_offers ADD COLUMN duration_label VARCHAR(60) NOT NULL DEFAULT ''4 à 6 mois'' AFTER city',
    'SELECT 1');
PREPARE s4 FROM @sql_stmt; EXECUTE s4; DEALLOCATE PREPARE s4;

SET @col_skills = (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'internship_offers' AND COLUMN_NAME = 'skills_required'
);
SET @sql_stmt = IF(@col_skills = 0,
    'ALTER TABLE internship_offers ADD COLUMN skills_required VARCHAR(255) NOT NULL DEFAULT '''' AFTER description',
    'SELECT 1');
PREPARE s5 FROM @sql_stmt; EXECUTE s5; DEALLOCATE PREPARE s5;

SET @col_sector = (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'internship_offers' AND COLUMN_NAME = 'company_sector'
);
SET @sql_stmt = IF(@col_sector = 0,
    'ALTER TABLE internship_offers ADD COLUMN company_sector VARCHAR(120) NOT NULL DEFAULT '''' AFTER company_name',
    'SELECT 1');
PREPARE s6 FROM @sql_stmt; EXECUTE s6; DEALLOCATE PREPARE s6;

SET @col_website = (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'internship_offers' AND COLUMN_NAME = 'company_website'
);
SET @sql_stmt = IF(@col_website = 0,
    'ALTER TABLE internship_offers ADD COLUMN company_website VARCHAR(255) NOT NULL DEFAULT '''' AFTER company_sector',
    'SELECT 1');
PREPARE s7 FROM @sql_stmt; EXECUTE s7; DEALLOCATE PREPARE s7;

SET @col_demo = (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'internship_offers' AND COLUMN_NAME = 'is_demo'
);
SET @sql_stmt = IF(@col_demo = 0,
    'ALTER TABLE internship_offers ADD COLUMN is_demo BOOLEAN NOT NULL DEFAULT TRUE AFTER status',
    'SELECT 1');
PREPARE s8 FROM @sql_stmt; EXECUTE s8; DEALLOCATE PREPARE s8;

SET @col_source = (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'internship_offers' AND COLUMN_NAME = 'source_note'
);
SET @sql_stmt = IF(@col_source = 0,
    'ALTER TABLE internship_offers ADD COLUMN source_note VARCHAR(255) NOT NULL DEFAULT ''Offre de démonstration UniSphere'' AFTER is_demo',
    'SELECT 1');
PREPARE s9 FROM @sql_stmt; EXECUTE s9; DEALLOCATE PREPARE s9;
