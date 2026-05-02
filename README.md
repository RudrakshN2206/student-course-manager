# Student Course Manager

This is a Spring Boot project for managing students and courses.

- `Course`
- `Student`

A course has many students, and each student belongs to one course.

## Features

- H2 database with 10 courses and 10 students.
- Add students and courses.
- View students and courses.
- Update students and courses.
- Custom inner join query between students and courses.
- Unit tests for repository and service classes.

## How to run

```powershell
.\mvnw.cmd spring-boot:run
```

Open:

```text
http://localhost:8080/students
```

## Run tests

```powershell
.\mvnw.cmd test
```

## H2 Console

```text
http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:student_course_db
User: sa
Password: leave blank
```
