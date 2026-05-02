package com.assignment.studentcourse.service;

import com.assignment.studentcourse.entity.Course;
import com.assignment.studentcourse.repository.CourseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CourseService courseService;

    @Test
    void testFindById() {
        Course course = new Course();
        course.setId(1L);
        course.setCode("CS101");
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));

        Course result = courseService.findById(1L);

        assertThat(result.getCode()).isEqualTo("CS101");
    }

    @Test
    void testFindByIdNotFound() {
        when(courseRepository.findById(44L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> courseService.findById(44L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Course not found");
    }

    @Test
    void testSaveCourse() {
        Course course = new Course();
        course.setCode("CS999");
        when(courseRepository.save(course)).thenReturn(course);

        Course result = courseService.save(course);

        assertThat(result.getCode()).isEqualTo("CS999");
        verify(courseRepository).save(course);
    }
}
