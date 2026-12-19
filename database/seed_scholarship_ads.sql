USE `Login`;

INSERT INTO `scholarship`
    (`title`, `category`, `program`, `description`, `opening_date`, `deadline`)
SELECT
    'Academic Excellence Scholarship', 'Merit', 'BS',
    'Support for undergraduate students pursuing strong academic achievement.',
    '2026-12-19', '2027-03-31'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `scholarship`
    WHERE `title` = 'Academic Excellence Scholarship'
);

INSERT INTO `scholarship`
    (`title`, `category`, `program`, `description`, `opening_date`, `deadline`)
SELECT
    'Need-Based Student Support Scholarship', 'Need', 'BS',
    'Financial support for undergraduate students continuing their studies.',
    '2026-12-19', '2027-04-15'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `scholarship`
    WHERE `title` = 'Need-Based Student Support Scholarship'
);

INSERT INTO `scholarship`
    (`title`, `category`, `program`, `description`, `opening_date`, `deadline`)
SELECT
    'Graduate Research Support Award', 'Merit', 'MS/MPhil',
    'Support for graduate students developing a research project.',
    '2026-12-19', '2027-04-30'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `scholarship`
    WHERE `title` = 'Graduate Research Support Award'
);

INSERT INTO `scholarship`
    (`title`, `category`, `program`, `description`, `opening_date`, `deadline`)
SELECT
    'Doctoral Research Fellowship', 'Merit', 'PhD',
    'Funding support for doctoral students advancing original research.',
    '2026-12-19', '2027-05-15'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `scholarship`
    WHERE `title` = 'Doctoral Research Fellowship'
);

INSERT INTO `scholarship`
    (`title`, `category`, `program`, `description`, `opening_date`, `deadline`)
SELECT
    'Women in STEM Scholarship', 'Merit', 'BS',
    'Support for undergraduate students pursuing science, technology, engineering, or mathematics.',
    '2026-12-19', '2027-05-31'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `scholarship`
    WHERE `title` = 'Women in STEM Scholarship'
);

INSERT INTO `scholarship`
    (`title`, `category`, `program`, `description`, `opening_date`, `deadline`)
SELECT
    'First-Generation Student Scholarship', 'Need', 'BS',
    'Financial support for undergraduate students who are the first in their family to pursue higher education.',
    '2026-12-19', '2027-06-15'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `scholarship`
    WHERE `title` = 'First-Generation Student Scholarship'
);

INSERT INTO `scholarship`
    (`title`, `category`, `program`, `description`, `opening_date`, `deadline`)
SELECT
    'Community Leadership Scholarship', 'Merit', 'BS',
    'Recognition for undergraduate students contributing to their communities through leadership and service.',
    '2026-12-19', '2027-06-30'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `scholarship`
    WHERE `title` = 'Community Leadership Scholarship'
);