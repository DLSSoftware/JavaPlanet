package com.example.course;

import com.example.course.entity.Course;
import com.example.course.repository.CourseRepository;
import com.example.course.service.CourseService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

// Pure unit tests: no database needed, so they run safely in the CI pipeline
@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CourseService courseService;

    @Test
    void shouldThrowNotFoundWhenCourseDoesNotExist() {
        when(courseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> courseService.getCourseById(99L))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void shouldSaveCourseWithNewId() {
        Course course = new Course();
        course.setId(7L);
        course.setTitle("Data Structures");
        when(courseRepository.save(any(Course.class))).thenAnswer(i -> i.getArgument(0));

        Course saved = courseService.addCourse(course);

        assertThat(saved.getId()).isNull();
        assertThat(saved.getTitle()).isEqualTo("Data Structures");
    }
}
