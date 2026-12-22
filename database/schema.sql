CREATE DATABASE IF NOT EXISTS `Login`
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE `Login`;

CREATE TABLE IF NOT EXISTS `Login` (
    `ID` INT NOT NULL AUTO_INCREMENT,
    `Name` VARCHAR(50) NOT NULL,
    `Email` VARCHAR(50) NOT NULL,
    `Password` VARCHAR(255) NOT NULL,
    `Role` ENUM('Student', 'Admin') NOT NULL,
    `Registration_No.` VARCHAR(25) NOT NULL,
    `Created_At` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`ID`),
    UNIQUE KEY `Unique` (`Email`),
    UNIQUE KEY `uq_login_registration` (`Registration_No.`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `scholarship` (
    `scholarship_id` INT NOT NULL AUTO_INCREMENT,
    `title` VARCHAR(150) NOT NULL,
    `category` VARCHAR(30) NOT NULL,
    `program` VARCHAR(50) NOT NULL,
    `description` TEXT NOT NULL,
    `opening_date` DATE NULL,
    `deadline` DATE NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`scholarship_id`),
    KEY `idx_scholarship_deadline` (`deadline`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `scholarship_application` (
    `application_id` BIGINT NOT NULL AUTO_INCREMENT,
    `tracking_id` VARCHAR(32) NOT NULL,
    `registration_number` VARCHAR(25) NOT NULL,
    `applicant_name` VARCHAR(100) NOT NULL,
    `email` VARCHAR(254) NOT NULL,
    `phone_number` VARCHAR(30) NOT NULL,
    `cgpa` VARCHAR(12) NOT NULL,
    `category` VARCHAR(30) NOT NULL,
    `scholarship_title` VARCHAR(150) NOT NULL,
    `income_range` VARCHAR(60) NOT NULL DEFAULT '',
    `statement_of_purpose` TEXT NOT NULL,
    `submitted_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `status` VARCHAR(40) NOT NULL DEFAULT 'Submitted',
    `feedback` TEXT NOT NULL,
    `feedback_at` DATETIME NULL,
    PRIMARY KEY (`application_id`),
    UNIQUE KEY `uq_scholarship_application_tracking` (`tracking_id`),
    KEY `idx_scholarship_application_student` (`registration_number`, `submitted_at`),
    CONSTRAINT `fk_scholarship_application_student`
        FOREIGN KEY (`registration_number`) REFERENCES `Login` (`Registration_No.`)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `application_document` (
    `document_id` BIGINT NOT NULL AUTO_INCREMENT,
    `application_id` BIGINT NOT NULL,
    `document_name` VARCHAR(255) NOT NULL,
    `stored_path` VARCHAR(1024) NULL,
    PRIMARY KEY (`document_id`),
    KEY `idx_application_document_application` (`application_id`),
    CONSTRAINT `fk_application_document_application`
        FOREIGN KEY (`application_id`) REFERENCES `scholarship_application` (`application_id`)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `scholarship_application_draft` (
    `registration_number` VARCHAR(25) NOT NULL,
    `applicant_name` VARCHAR(100) NOT NULL,
    `email` VARCHAR(254) NOT NULL DEFAULT '',
    `phone_number` VARCHAR(30) NOT NULL DEFAULT '',
    `cgpa` VARCHAR(12) NOT NULL DEFAULT '',
    `category` VARCHAR(30) NOT NULL DEFAULT 'Need',
    `scholarship_title` VARCHAR(150) NOT NULL DEFAULT '',
    `income_range` VARCHAR(60) NOT NULL DEFAULT '',
    `statement_of_purpose` TEXT NOT NULL,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`registration_number`),
    CONSTRAINT `fk_scholarship_application_draft_student`
        FOREIGN KEY (`registration_number`) REFERENCES `Login` (`Registration_No.`)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `application_draft_document` (
    `draft_document_id` BIGINT NOT NULL AUTO_INCREMENT,
    `registration_number` VARCHAR(25) NOT NULL,
    `document_name` VARCHAR(255) NOT NULL,
    `stored_path` VARCHAR(1024) NULL,
    PRIMARY KEY (`draft_document_id`),
    KEY `idx_application_draft_document_student` (`registration_number`),
    CONSTRAINT `fk_application_draft_document_draft`
        FOREIGN KEY (`registration_number`)
        REFERENCES `scholarship_application_draft` (`registration_number`)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;