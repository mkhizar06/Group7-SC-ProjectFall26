USE `Login`;

SET @sql = IF(
    NOT EXISTS(
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'application_document'
          AND COLUMN_NAME = 'stored_path'
    ),
    'ALTER TABLE `application_document` ADD COLUMN `stored_path` VARCHAR(1024) NULL',
    'SELECT 1'
);
PREPARE migration_statement FROM @sql;
EXECUTE migration_statement;
DEALLOCATE PREPARE migration_statement;

SET @sql = IF(
    NOT EXISTS(
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'application_draft_document'
          AND COLUMN_NAME = 'stored_path'
    ),
    'ALTER TABLE `application_draft_document` ADD COLUMN `stored_path` VARCHAR(1024) NULL',
    'SELECT 1'
);
PREPARE migration_statement FROM @sql;
EXECUTE migration_statement;
DEALLOCATE PREPARE migration_statement;