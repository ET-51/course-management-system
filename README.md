# Course Management System

**Java · Oracle Database · SQL · JDBC**

A university Java console application for managing academic course records in an Oracle database. Users can display courses, look up a course by code, add a new course, update selected fields, or delete a record from an interactive text menu.

## Features

- **Browse** stored courses, sorted by course code.
- **Search** for an individual course by its code.
- **Create** a record with course code, title, semester, year, and grade.
- **Update** one or more fields without replacing the entire course record.
- **Delete** a record after looking up its course code.
- **Database access:** JDBC and SQL prepared statements, with resources closed using Java's try-with-resources.

The application runs in a terminal. It is **not** a website or graphical desktop application.

## Project structure

```text
course-management-system/
├── src/coursesproject/CoursesProject.java  # Java application
├── database/schema.sql                     # Reconstructed Oracle table definition
├── database/sample_data.sql                # Optional fictional sample records
├── .gitignore
└── README.md
```

## Requirements

- Java Development Kit (JDK) **17 or later** (compiled here using JDK 21).
- A running **Oracle database** you can connect to (e.g., Oracle Database Free or an existing Oracle XE installation).
- An **Oracle JDBC driver** compatible with your JDK, such as `ojdbc11.jar`, downloaded separately from Oracle. The driver is not included in this repository.
- An Oracle database user with permission to create/read/modify its own `Courses` table.

> **Important:** The original university project used a local Oracle database. This repository contains the Java code and a reconstructed table schema, **not** an Oracle server or a complete preconfigured database. The application requires Oracle to run its CRUD features.

## Database setup

1. Start your Oracle database and connect using Oracle SQL Developer, SQLcl, or another Oracle SQL client with an account that can create tables.
2. Run `database/schema.sql` to create the `Courses` table in that account's schema. If you already have a `Courses` table, check its definition before creating another.
3. Optionally run `database/sample_data.sql` to add two fictional sample rows.
4. Note your **JDBC connection URL**, database username, and password. The exact JDBC URL depends on your local Oracle configuration.

Typical JDBC URL formats:

```text
# Example for a modern Oracle Free pluggable database (confirm your service name)
jdbc:oracle:thin:@//localhost:1521/FREEPDB1

# Example for older Oracle XE installs using the XE SID
jdbc:oracle:thin:@localhost:1521:xe
```

## Compile and run

First download the appropriate Oracle JDBC `.jar` driver to your computer. Use its actual location in the run command; the examples below use `ojdbc11.jar`.

### Windows PowerShell

From the repository's top-level folder:

```powershell
$env:COURSE_DB_URL = "jdbc:oracle:thin:@//localhost:1521/FREEPDB1"
$env:COURSE_DB_USER = "YOUR_DATABASE_USERNAME"
$env:COURSE_DB_PASSWORD = "YOUR_DATABASE_PASSWORD"

javac -d out src/coursesproject/CoursesProject.java
java -cp "out;C:\path\to\ojdbc11.jar" coursesproject.CoursesProject
```

### macOS / Linux shell

```bash
export COURSE_DB_URL='jdbc:oracle:thin:@//localhost:1521/FREEPDB1'
export COURSE_DB_USER='YOUR_DATABASE_USERNAME'
export COURSE_DB_PASSWORD='YOUR_DATABASE_PASSWORD'

javac -d out src/coursesproject/CoursesProject.java
java -cp 'out:/path/to/ojdbc11.jar' coursesproject.CoursesProject
```

Replace the sample connection details with your own. **Do not put your real database credentials into source files or GitHub commits.**

When connected, the menu provides choices **0–5**:

```text
0 - Exit
1 - View all courses
2 - Insert a course
3 - Delete a course
4 - Update a course
5 - View a specific course
```

## How it works

The program uses a JDBC `Connection` for the session and `PreparedStatement` queries for database operations. An update statement is assembled from whichever fields the user chooses to change. The program checks whether a course exists before deleting or updating it.

## Project background and scope

This is an **academic Java/Oracle database project**, packaged for portfolio review. Its original console-based CRUD behavior has been retained. For public sharing, hard-coded database credentials and local NetBeans build settings were removed, environment-variable configuration was added, and the SQL table definition was reconstructed from the application's queries. Database-operation errors now return the user to the menu.

### Limitations

- No web interface, authentication, or hosted demo is provided.
- A working Oracle database and separately installed JDBC driver are required.
- Input checks and error messages are basic; this is an educational project rather than a production-grade registrar system.
- The database SQL setup is **reconstructed**, not an original SQL script from the submitted university archive.
- A live database integration test has not been performed for this cleaned copy; see the validation status below.

## Validation status

- **Java compilation:** Tested using JDK 21.
- **Configuration handling:** Tested the startup behavior with required environment variables missing.
- **Oracle integration:** Not tested here; an Oracle server and driver were not available in the review environment.

The published code and database setup are intended as a reproducible starting point; verify against a local Oracle instance before claiming the entire application has been tested end-to-end.
