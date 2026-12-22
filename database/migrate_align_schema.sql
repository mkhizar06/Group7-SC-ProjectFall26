USE `Login`;

-- 1. Align database and table collations to utf8mb4_unicode_ci
ALTER DATABASE `Login`
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Drop existing FKs before converting table character sets/collations
SET @sql = IF(
    EXISTS(
        SELECT 1
        FROM information_schema.TABLE_CONSTRAINTS
        WHERE CONSTRAINT_SCHEMA = DATABASE()
          AND TABLE_NAME = 'application_document'
          AND CONSTRAINT_NAME = 'fk_application_document_application'
          AND CONSTRAINT_TYPE = 'FOREIGN KEY'
    ),
    'ALTER TABLE `application_document` DROP FOREIGN KEY `fk_application_document_application`',
    'SELECT 1'
);
PREPARE migration_statement FROM @sql;
EXECUTE migration_statement;
DEALLOCATE PREPARE migration_statement;

SET @sql = IF(
    EXISTS(
        SELECT 1
        FROM information_schema.TABLE_CONSTRAINTS
        WHERE CONSTRAINT_SCHEMA = DATABASE()
          AND TABLE_NAME = 'application_draft_document'
          AND CONSTRAINT_NAME = 'fk_application_draft_document_draft'
          AND CONSTRAINT_TYPE = 'FOREIGN KEY'
    ),
    'ALTER TABLE `application_draft_document` DROP FOREIGN KEY `fk_application_draft_document_draft`',
    'SELECT 1'
);
PREPARE migration_statement FROM @sql;
EXECUTE migration_statement;
DEALLOCATE PREPARE migration_statement;

SET @sql = IF(
    EXISTS(
        SELECT 1
        FROM information_schema.TABLE_CONSTRAINTS
        WHERE CONSTRAINT_SCHEMA = DATABASE()
          AND TABLE_NAME = 'scholarship_application'
          AND CONSTRAINT_NAME = 'fk_scholarship_application_student'
          AND CONSTRAINT_TYPE = 'FOREIGN KEY'
    ),
    'ALTER TABLE `scholarship_application` DROP FOREIGN KEY `fk_scholarship_application_student`',
    'SELECT 1'
);
PREPARE migration_statement FROM @sql;
EXECUTE migration_statement;
DEALLOCATE PREPARE migration_statement;

SET @sql = IF(
    EXISTS(
        SELECT 1
        FROM information_schema.TABLE_CONSTRAINTS
        WHERE CONSTRAINT_SCHEMA = DATABASE()
          AND TABLE_NAME = 'scholarship_application_draft'
          AND CONSTRAINT_NAME = 'fk_scholarship_application_draft_student'
          AND CONSTRAINT_TYPE = 'FOREIGN KEY'
    ),
    'ALTER TABLE `scholarship_application_draft` DROP FOREIGN KEY `fk_scholarship_application_draft_student`',
    'SELECT 1'
);
PREPARE migration_statement FROM @sql;
EXECUTE migration_statement;
DEALLOCATE PREPARE migration_statement;

ALTER TABLE `Login` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `scholarship` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `scholarship_application` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `application_document` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `scholarship_application_draft` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `application_draft_document` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 2. Widen Login.Password from VARCHAR(50) to VARCHAR(255)
ALTER TABLE `Login`
    MODIFY COLUMN `Password` VARCHAR(255) NOT NULL;

-- 3. Ensure UNIQUE constraint on Login.Registration_No.
SET @sql = IF(
    NOT EXISTS(
        SELECT 1
        FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'Login'
          AND INDEX_NAME = 'uq_login_registration'
    ),
    'ALTER TABLE `Login` ADD UNIQUE KEY `uq_login_registration` (`Registration_No.`)',
    'SELECT 1'
);
PREPARE migration_statement FROM @sql;
EXECUTE migration_statement;
DEALLOCATE PREPARE migration_statement;

-- 4. Add dynamic created_at column to scholarship (no status column)
SET @sql = IF(
    NOT EXISTS(
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'scholarship'
          AND COLUMN_NAME = 'created_at'
    ),
    'ALTER TABLE `scholarship` ADD COLUMN `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP',
    'SELECT 1'
);
PREPARE migration_statement FROM @sql;
EXECUTE migration_statement;
DEALLOCATE PREPARE migration_statement;

-- Replace legacy idx_scholarship_status_deadline with idx_scholarship_deadline
SET @sql = IF(
    EXISTS(
        SELECT 1
        FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'scholarship'
          AND INDEX_NAME = 'idx_scholarship_status_deadline'
    ),
    'ALTER TABLE `scholarship` DROP INDEX `idx_scholarship_status_deadline`',
    'SELECT 1'
);
PREPARE migration_statement FROM @sql;
EXECUTE migration_statement;
DEALLOCATE PREPARE migration_statement;

SET @sql = IF(
    NOT EXISTS(
        SELECT 1
        FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'scholarship'
          AND INDEX_NAME = 'idx_scholarship_deadline'
    ),
    'ALTER TABLE `scholarship` ADD KEY `idx_scholarship_deadline` (`deadline`)',
    'SELECT 1'
);
PREPARE migration_statement FROM @sql;
EXECUTE migration_statement;
DEALLOCATE PREPARE migration_statement;

-- 5. Restore document FKs and add student registration_number FKs
ALTER TABLE `application_document`
    ADD CONSTRAINT `fk_application_document_application`
        FOREIGN KEY (`application_id`) REFERENCES `scholarship_application` (`application_id`)
        ON DELETE CASCADE;

ALTER TABLE `application_draft_document`
    ADD CONSTRAINT `fk_application_draft_document_draft`
        FOREIGN KEY (`registration_number`) REFERENCES `scholarship_application_draft` (`registration_number`)
        ON DELETE CASCADE;

ALTER TABLE `scholarship_application`
    ADD CONSTRAINT `fk_scholarship_application_student`
        FOREIGN KEY (`registration_number`) REFERENCES `Login` (`Registration_No.`)
        ON UPDATE CASCADE ON DELETE RESTRICT;

ALTER TABLE `scholarship_application_draft`
    ADD CONSTRAINT `fk_scholarship_application_draft_student`
        FOREIGN KEY (`registration_number`) REFERENCES `Login` (`Registration_No.`)
        ON UPDATE CASCADE ON DELETE CASCADE;
