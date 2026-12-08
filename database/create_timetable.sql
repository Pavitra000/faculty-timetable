-- create_timetable.sql : creates database and tables (no foreign keys; see alter_timetable.sql)
CREATE DATABASE IF NOT EXISTS timetable_db;
USE timetable_db;

CREATE TABLE app_user (
    user_id         INT          NOT NULL AUTO_INCREMENT,
    email           VARCHAR(100) NOT NULL,
    role            VARCHAR(10)  NOT NULL,
    PRIMARY KEY (user_id)
);

CREATE TABLE faculty (
    faculty_id      INT          NOT NULL AUTO_INCREMENT,
    name            VARCHAR(100) NOT NULL,
    user_id         INT          NOT NULL,
    PRIMARY KEY (faculty_id)
);

CREATE TABLE specialization (
    specialization_id INT          NOT NULL AUTO_INCREMENT,
    name              VARCHAR(100) NOT NULL,
    PRIMARY KEY (specialization_id)
);

CREATE TABLE room (
    room_id         INT          NOT NULL AUTO_INCREMENT,
    room_number     VARCHAR(20)  NOT NULL,
    PRIMARY KEY (room_id)
);

CREATE TABLE course (
    course_id         INT          NOT NULL AUTO_INCREMENT,
    course_code       VARCHAR(20)  NOT NULL,
    course_name       VARCHAR(100) NOT NULL,
    specialization_id INT          NOT NULL,
    faculty_id        INT          NOT NULL,
    PRIMARY KEY (course_id)
);

CREATE TABLE student (
    student_id      INT          NOT NULL AUTO_INCREMENT,
    roll_number     VARCHAR(20)  NOT NULL,
    name            VARCHAR(100) NOT NULL,
    email           VARCHAR(100) NOT NULL,
    PRIMARY KEY (student_id)
);

CREATE TABLE enrollment (
    student_id      INT          NOT NULL,
    course_id       INT          NOT NULL,
    PRIMARY KEY (student_id, course_id)
);

CREATE TABLE timetable_slot (
    slot_id         INT          NOT NULL AUTO_INCREMENT,
    course_id       INT          NOT NULL,
    room_id         INT          NOT NULL,
    day_of_week     VARCHAR(10)  NOT NULL,
    start_time      TIME         NOT NULL,
    end_time        TIME         NOT NULL,
    PRIMARY KEY (slot_id)
);
