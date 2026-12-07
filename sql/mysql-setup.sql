-- Tag 9 – JPA Relationen (2): Schema für MySQL 8 / MariaDB
-- Nur nötig, wenn du das Schema selbst anlegen willst
-- (dann in persistence.xml schema-generation auf "none" stellen).
-- Mit "drop-and-create"/"create" legt JPA dieselben Tabellen selbst an.
--
-- Datenbank aus dem Beitrag:
--   docker run --name mysql-jpa -e MYSQL_ROOT_PASSWORD=secret \
--     -e MYSQL_DATABASE=jpadb -p 3306:3306 -d mysql:8

USE jpadb;

-- @OneToOne (Tag 8)
CREATE TABLE user_profiles (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name    VARCHAR(50),
    last_name     VARCHAR(50),
    date_of_birth DATE
);

CREATE TABLE users (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(255) NOT NULL UNIQUE,
    email      VARCHAR(255) NOT NULL,
    profile_id BIGINT,
    FOREIGN KEY (profile_id) REFERENCES user_profiles(id)
);

-- @OneToMany / @ManyToOne: der Fremdschlüssel liegt auf der "vielen" Seite
CREATE TABLE orders (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(255) NOT NULL UNIQUE,
    total_amount DECIMAL(10,2),
    created_at   DATETIME,
    status       VARCHAR(255),
    user_id      BIGINT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- @ManyToMany: Student ↔ Course über die Join Table student_courses
CREATE TABLE students (
    id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    name  VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE courses (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    credits     INT NOT NULL
);

CREATE TABLE student_courses (
    student_id BIGINT NOT NULL,
    course_id  BIGINT NOT NULL,
    PRIMARY KEY (student_id, course_id),
    FOREIGN KEY (student_id) REFERENCES students(id),
    FOREIGN KEY (course_id)  REFERENCES courses(id)
);

-- Lösung Mini-Challenge: Course ↔ Tag
CREATE TABLE tags (
    id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE course_tags (
    tag_id    BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    PRIMARY KEY (tag_id, course_id),
    FOREIGN KEY (tag_id)    REFERENCES tags(id),
    FOREIGN KEY (course_id) REFERENCES courses(id)
);
