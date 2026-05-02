package com.assignment.studentcourse.service;

import com.assignment.studentcourse.entity.Student;
import com.assignment.studentcourse.repository.StudentCourseView;
import com.assignment.studentcourse.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public List<Student> findAll() {
        return studentRepository.findAll();
    }

    public Student findById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with id: " + id));
    }

    public Student save(Student student) {
        return studentRepository.save(student);
    }

    public List<StudentCourseView> findStudentCourseDetails() {
        return studentRepository.findStudentCourseDetails();
    }
}
