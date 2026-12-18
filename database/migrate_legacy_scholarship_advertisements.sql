USE `Login`;

-- Import the legacy scholarship_advertisements table into Login before running this script.
-- This copies matching advertisement fields into the shared table without deleting the source.
INSERT INTO `scholarship` (
    `title`, `category`, `program`, `description`, `eligibility`, `amount`,
    `opening_date`, `deadline`, `status`
)
SELECT legacy.`title`, legacy.`category`, legacy.`program`, legacy.`description`,
       '', 0, legacy.`opening_date`, legacy.`application_deadline`,
       CASE WHEN legacy.`is_published` = 1 THEN 'ACTIVE' ELSE 'UNPUBLISHED' END
FROM `scholarship_advertisements` AS legacy
WHERE NOT EXISTS (
    SELECT 1
    FROM `scholarship` AS current_row
    WHERE current_row.`title` = legacy.`title`
      AND current_row.`category` = legacy.`category`
      AND current_row.`program` = legacy.`program`
      AND current_row.`opening_date` <=> legacy.`opening_date`
      AND current_row.`deadline` <=> legacy.`application_deadline`
);