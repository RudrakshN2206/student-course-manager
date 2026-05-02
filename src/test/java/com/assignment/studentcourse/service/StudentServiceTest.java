package com.assignment.studentcourse.service;

import com.assignment.studentcourse.entity.Student;
import com.assignment.studentcourse.repository.StudentCourseView;
import com.assignment.studentcourse.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    @Test
    void testFindById() {
        Student student = new Student();
        student.setId(1L);
        student.setName("Ananya Sharma");
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        Student result = studentService.findById(1L);

        assertThat(result.getName()).isEqualTo("Ananya Sharma");
    }

    @Test
    void testFindByIdNotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.findById(99L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Student not found");
    }

    @Test
    void testSaveStudent() {
        Student student = new Student();
        student.setName("Saved Student");
        when(studentRepository.save(student)).thenReturn(student);

        Student result = studentService.save(student);

        assertThat(result.getName()).isEqualTo("Saved Student");
        verify(studentRepository).save(student);
    }

    @Test
    void testJoinQueryService() {
        when(studentRepository.findStudentCourseDetails()).thenReturn(Collections.<StudentCourseView>emptyList());

        List<StudentCourseView> result = studentService.findStudentCourseDetails();

        assertThat(result).isEmpty();
        verify(studentRepository).findStudentCourseDetails();
    }
}
