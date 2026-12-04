-- Reconstructed Oracle schema based on the SQL statements in CoursesProject.java.
-- Execute as an Oracle user that can create tables (not as SYS).
-- If a COURSES table already exists in your schema, review before running.
CREATE TABLE Courses (
    Code VARCHAR2(20) PRIMARY KEY,
    Title VARCHAR2(150) NOT NULL,
    Semester VARCHAR2(20) NOT NULL,
    Year NUMBER(4) NOT NULL,
    Grade VARCHAR2(10) NOT NULL
);
