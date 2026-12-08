-- alter_timetable.sql: constraints and indexes for the Faculty Display TimeTable schema.
-- Run once after create_timetable.sql on a fresh database.
USE timetable_db;

ALTER TABLE app_user
    ADD CONSTRAINT uq_app_user_email UNIQUE (email),
    ADD CONSTRAINT ck_app_user_role CHECK (role IN ('ADMIN', 'FACULTY'));

ALTER TABLE faculty
    ADD CONSTRAINT uq_faculty_user UNIQUE (user_id),
    ADD CONSTRAINT fk_faculty_user FOREIGN KEY (user_id) REFERENCES app_user (user_id);

ALTER TABLE specialization
    ADD CONSTRAINT uq_specialization_name UNIQUE (name);

ALTER TABLE room
    ADD CONSTRAINT uq_room_number UNIQUE (room_number);

ALTER TABLE course
    ADD CONSTRAINT uq_course_code UNIQUE (course_code),
    ADD CONSTRAINT fk_course_specialization FOREIGN KEY (specialization_id)
        REFERENCES specialization (specialization_id),
    ADD CONSTRAINT fk_course_faculty FOREIGN KEY (faculty_id)
        REFERENCES faculty (faculty_id);

ALTER TABLE student
    ADD CONSTRAINT uq_student_roll UNIQUE (roll_number);

ALTER TABLE enrollment
    ADD CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id)
        REFERENCES student (student_id),
    ADD CONSTRAINT fk_enrollment_course FOREIGN KEY (course_id)
        REFERENCES course (course_id);

ALTER TABLE timetable_slot
    ADD CONSTRAINT ck_slot_day CHECK (day_of_week IN
        ('MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY')),
    ADD CONSTRAINT ck_slot_time CHECK (start_time < end_time),
    ADD CONSTRAINT fk_slot_course FOREIGN KEY (course_id)
        REFERENCES course (course_id),
    ADD CONSTRAINT fk_slot_room FOREIGN KEY (room_id)
        REFERENCES room (room_id);

CREATE INDEX idx_course_faculty ON course (faculty_id);
CREATE INDEX idx_enrollment_course ON enrollment (course_id);
