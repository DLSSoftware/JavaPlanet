package com.example.student;

import com.example.student.entity.Student;
import com.example.student.repository.StudentRepository;
import com.example.student.service.StudentService;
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
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    @Test
    void shouldThrowNotFoundWhenStudentDoesNotExist() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.getStudentById(99L))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void shouldSaveStudentWithNewId() {
        Student student = new Student();
        student.setId(5L);
        student.setName("Ravi");
        when(studentRepository.save(any(Student.class))).thenAnswer(i -> i.getArgument(0));

        Student saved = studentService.addStudent(student);

        assertThat(saved.getId()).isNull();
        assertThat(saved.getName()).isEqualTo("Ravi");
    }
}
