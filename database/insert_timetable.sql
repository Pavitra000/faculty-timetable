USE timetable_db;

SET @admin_email = 'adminemail';
SET @faculty1_email = 'faculty1email';
SET @faculty2_email = 'faculty2email';

START TRANSACTION;

-- Add / update the accounts used by Google OAuth.
INSERT INTO app_user (email, role) VALUES
    (@admin_email, 'ADMIN'),
    (@faculty1_email, 'FACULTY'),
    (@faculty2_email, 'FACULTY')
ON DUPLICATE KEY UPDATE role = VALUES(role);

-- Add / update faculty profiles by looking up user_id; no hard-coded auto-increment IDs.
INSERT INTO faculty (name, user_id)
SELECT 'Dr. Anita Rao', user_id FROM app_user WHERE email = @faculty1_email
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO faculty (name, user_id)
SELECT 'Dr. Suresh Kumar', user_id FROM app_user WHERE email = @faculty2_email
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO specialization (name) VALUES
    ('Software Engineering'), ('Data Science'), ('Networks')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO room (room_number) VALUES
    ('A-101'), ('A-102'), ('B-201'), ('B-202')
ON DUPLICATE KEY UPDATE room_number = VALUES(room_number);

-- Course rows use their natural keys and the linked faculty/specialization records.
INSERT INTO course (course_code, course_name, specialization_id, faculty_id)
SELECT 'CS501', 'Software Architecture', sp.specialization_id, f.faculty_id
FROM specialization sp
JOIN app_user u ON u.email = @faculty1_email
JOIN faculty f ON f.user_id = u.user_id
WHERE sp.name = 'Software Engineering'
ON DUPLICATE KEY UPDATE course_name = VALUES(course_name),
    specialization_id = VALUES(specialization_id), faculty_id = VALUES(faculty_id);

INSERT INTO course (course_code, course_name, specialization_id, faculty_id)
SELECT 'CS502', 'Machine Learning', sp.specialization_id, f.faculty_id
FROM specialization sp
JOIN app_user u ON u.email = @faculty1_email
JOIN faculty f ON f.user_id = u.user_id
WHERE sp.name = 'Data Science'
ON DUPLICATE KEY UPDATE course_name = VALUES(course_name),
    specialization_id = VALUES(specialization_id), faculty_id = VALUES(faculty_id);

INSERT INTO course (course_code, course_name, specialization_id, faculty_id)
SELECT 'CS503', 'Computer Networks', sp.specialization_id, f.faculty_id
FROM specialization sp
JOIN app_user u ON u.email = @faculty2_email
JOIN faculty f ON f.user_id = u.user_id
WHERE sp.name = 'Networks'
ON DUPLICATE KEY UPDATE course_name = VALUES(course_name),
    specialization_id = VALUES(specialization_id), faculty_id = VALUES(faculty_id);

INSERT INTO course (course_code, course_name, specialization_id, faculty_id)
SELECT 'CS504', 'Big Data Analytics', sp.specialization_id, f.faculty_id
FROM specialization sp
JOIN app_user u ON u.email = @faculty2_email
JOIN faculty f ON f.user_id = u.user_id
WHERE sp.name = 'Data Science'
ON DUPLICATE KEY UPDATE course_name = VALUES(course_name),
    specialization_id = VALUES(specialization_id), faculty_id = VALUES(faculty_id);

INSERT INTO student (roll_number, name, email) VALUES
    ('S001', 'Aarav Sharma', 'aarav@student.edu'),
    ('S002', 'Diya Patel', 'diya@student.edu'),
    ('S003', 'Rohan Mehta', 'rohan@student.edu'),
    ('S004', 'Sneha Iyer', 'sneha@student.edu'),
    ('S005', 'Karan Verma', 'karan@student.edu'),
    ('S006', 'Meera Nair', 'meera@student.edu')
ON DUPLICATE KEY UPDATE name = VALUES(name), email = VALUES(email);

-- Enrollment is many-to-many; INSERT IGNORE avoids duplicate composite primary keys.
INSERT IGNORE INTO enrollment (student_id, course_id)
SELECT st.student_id, c.course_id
FROM (
    SELECT 'S001' AS roll_number, 'CS501' AS course_code UNION ALL
    SELECT 'S002', 'CS501' UNION ALL SELECT 'S003', 'CS501' UNION ALL SELECT 'S004', 'CS501' UNION ALL
    SELECT 'S001', 'CS502' UNION ALL SELECT 'S003', 'CS502' UNION ALL SELECT 'S005', 'CS502' UNION ALL
    SELECT 'S002', 'CS503' UNION ALL SELECT 'S004', 'CS503' UNION ALL SELECT 'S006', 'CS503' UNION ALL
    SELECT 'S005', 'CS504' UNION ALL SELECT 'S006', 'CS504' UNION ALL SELECT 'S001', 'CS504'
) mapping
JOIN student st ON st.roll_number = mapping.roll_number
JOIN course c ON c.course_code = mapping.course_code;

-- Multiple rows for a course represent its different weekly meeting times.
-- The NOT EXISTS check makes this seed safe to execute more than once.
INSERT INTO timetable_slot (course_id, room_id, day_of_week, start_time, end_time)
SELECT c.course_id, r.room_id, slots.day_of_week, slots.start_time, slots.end_time
FROM (
    SELECT 'CS501' AS course_code, 'A-101' AS room_number, 'MONDAY' AS day_of_week,
           '09:00:00' AS start_time, '10:00:00' AS end_time UNION ALL
    SELECT 'CS501', 'A-101', 'WEDNESDAY', '09:00:00', '10:00:00' UNION ALL
    SELECT 'CS502', 'A-102', 'TUESDAY', '11:00:00', '12:30:00' UNION ALL
    SELECT 'CS502', 'A-102', 'THURSDAY', '11:00:00', '12:30:00' UNION ALL
    SELECT 'CS503', 'B-201', 'MONDAY', '10:00:00', '11:00:00' UNION ALL
    SELECT 'CS503', 'B-201', 'FRIDAY', '10:00:00', '11:00:00' UNION ALL
    SELECT 'CS504', 'B-202', 'WEDNESDAY', '14:00:00', '15:30:00' UNION ALL
    SELECT 'CS504', 'B-202', 'FRIDAY', '14:00:00', '15:30:00'
) slots
JOIN course c ON c.course_code = slots.course_code
JOIN room r ON r.room_number = slots.room_number
WHERE NOT EXISTS (
    SELECT 1 FROM timetable_slot existing
    WHERE existing.course_id = c.course_id
      AND existing.day_of_week = slots.day_of_week
      AND existing.start_time = slots.start_time
      AND existing.end_time = slots.end_time
);

COMMIT;
