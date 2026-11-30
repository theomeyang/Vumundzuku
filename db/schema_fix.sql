-- Schema migration for the updated entities (MySQL 8.0).
-- Back up first:
--   & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqldump.exe" -u root -p vumundzuku > backup_before_fix.sql
-- Run:
--   Get-Content db\schema_fix.sql | & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p vumundzuku

USE vumundzuku;

-- 1. Element-collection tables for Application.universityNames / courseNames
CREATE TABLE IF NOT EXISTS application_universities (
    application_id  BIGINT       NOT NULL,
    university_name VARCHAR(255) NOT NULL,
    CONSTRAINT fk_application_universities_application
        FOREIGN KEY (application_id) REFERENCES applications (application_id)
);

CREATE TABLE IF NOT EXISTS application_courses (
    application_id BIGINT       NOT NULL,
    course_name    VARCHAR(255) NOT NULL,
    CONSTRAINT fk_application_courses_application
        FOREIGN KEY (application_id) REFERENCES applications (application_id)
);

-- 2. Copy existing JSON arrays into the new tables (preserves data)
INSERT INTO application_universities (application_id, university_name)
SELECT a.application_id, jt.name
FROM applications a,
     JSON_TABLE(a.university_name, '$[*]' COLUMNS (name VARCHAR(255) PATH '$')) AS jt
WHERE a.university_name IS NOT NULL;

INSERT INTO application_courses (application_id, course_name)
SELECT a.application_id, jt.name
FROM applications a,
     JSON_TABLE(a.course_name, '$[*]' COLUMNS (name VARCHAR(255) PATH '$')) AS jt
WHERE a.course_name IS NOT NULL;

-- 3. Remove the old JSON columns (no longer mapped)
ALTER TABLE applications DROP COLUMN university_name;
ALTER TABLE applications DROP COLUMN course_name;

-- 4. Replace obsolete status values (ApplicationStatus has no 'SUBMITTED')
UPDATE applications
SET application_status = 'IN_PROGRESS'
WHERE application_status NOT IN ('IN_PROGRESS', 'ACTION_REQUIRED', 'DONE');

-- 5. Column name must match the entity mapping (user_id)
ALTER TABLE users CHANGE COLUMN User_id user_id BIGINT NOT NULL AUTO_INCREMENT;

-- 6. Enforce one application per user (matches the entity's unique join column)
--    Fails if duplicates exist; check with:
--      SELECT user_id, COUNT(*) FROM applications GROUP BY user_id HAVING COUNT(*) > 1;
ALTER TABLE applications ADD CONSTRAINT uk_applications_user UNIQUE (user_id);

-- 7. Verify
SHOW TABLES;
DESCRIBE users;
DESCRIBE applications;
DESCRIBE application_universities;
DESCRIBE application_courses;
DESCRIBE documents;
