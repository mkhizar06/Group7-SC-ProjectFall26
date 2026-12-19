USE `Login`;

SET @sql = IF(
    EXISTS(
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'scholarship'
          AND COLUMN_NAME = 'eligibility'
    ),
    'ALTER TABLE `scholarship` MODIFY COLUMN `eligibility` TEXT NULL',
    'SELECT 1'
);
PREPARE migration_statement FROM @sql;
EXECUTE migration_statement;
DEALLOCATE PREPARE migration_statement;

SET @sql = IF(
    EXISTS(
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'scholarship'
          AND COLUMN_NAME = 'amount'
    ),
    'ALTER TABLE `scholarship` MODIFY COLUMN `amount` DECIMAL(12, 2) NULL DEFAULT 0',
    'SELECT 1'
);
PREPARE migration_statement FROM @sql;
EXECUTE migration_statement;
DEALLOCATE PREPARE migration_statement;
