package com.assignment.studentcourse.repository;

import com.assignment.studentcourse.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {

    @Query("select s.name as studentName, s.email as studentEmail, s.semester as semester, " +
            "c.code as courseCode, c.title as courseTitle " +
            "from Student s inner join s.course c order by s.id")
    List<StudentCourseView> findStudentCourseDetails();
}
