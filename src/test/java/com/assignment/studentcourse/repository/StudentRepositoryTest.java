package com.assignment.studentcourse.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class StudentRepositoryTest {

    @Autowired
    private StudentRepository studentRepository;

    @Test
    void testJoinQuery() {
        List<StudentCourseView> results = studentRepository.findStudentCourseDetails();

        assertThat(results).hasSize(10);
        assertThat(results).extracting(StudentCourseView::getStudentName)
                .contains("Ananya Sharma");
        assertThat(results).extracting(StudentCourseView::getCourseCode)
                .contains("CS101");
    }
}
