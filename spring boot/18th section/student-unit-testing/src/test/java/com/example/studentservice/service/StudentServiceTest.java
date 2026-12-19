package com.example.studentservice.service;

import com.example.unittest.model.Student;
import com.example.unittest.repository.StudentRepository;
import com.example.unittest.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;   // fake repository - no real database

    @InjectMocks
    private StudentService studentService;         // class under test

    private Student student;

    @BeforeEach
    void setUp() {
        student = new Student(1L, "Raja", "raja@example.com", "Computer Science");
    }

    // ---------- getAllStudents ----------

    @Test
    @DisplayName("getAllStudents returns every student from the repository")
    void getAllStudents_returnsList() {
        Student second = new Student(2L, "Anu", "anu@example.com", "Mathematics");
        when(studentRepository.findAll()).thenReturn(Arrays.asList(student, second));

        List<Student> result = studentService.getAllStudents();

        assertThat(result).hasSize(2).containsExactly(student, second);
        verify(studentRepository).findAll();
    }

    @Test
    @DisplayName("getAllStudents returns an empty list when no students exist")
    void getAllStudents_returnsEmptyList() {
        when(studentRepository.findAll()).thenReturn(List.of());

        assertThat(studentService.getAllStudents()).isEmpty();
    }

    // ---------- getStudentById ----------

    @Test
    @DisplayName("getStudentById returns the student when the id exists")
    void getStudentById_found() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        Student result = studentService.getStudentById(1L);

        assertEquals("Raja", result.getName());
        assertEquals("raja@example.com", result.getEmail());
    }

    @Test
    @DisplayName("getStudentById throws 404 when the id is missing")
    void getStudentById_notFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> studentService.getStudentById(99L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertEquals("Student not found with id: 99", ex.getReason());
    }

    // ---------- createStudent ----------

    @Test
    @DisplayName("createStudent saves and returns the student when the email is new")
    void createStudent_success() {
        when(studentRepository.existsByEmail("raja@example.com")).thenReturn(false);
        when(studentRepository.save(student)).thenReturn(student);

        Student saved = studentService.createStudent(student);

        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isEqualTo(1L);
        verify(studentRepository).save(student);
    }

    @Test
    @DisplayName("createStudent throws 409 and never saves when the email exists")
    void createStudent_duplicateEmail() {
        when(studentRepository.existsByEmail("raja@example.com")).thenReturn(true);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> studentService.createStudent(student));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(studentRepository, never()).save(any(Student.class));
    }

    // ---------- updateStudent ----------

    @Test
    @DisplayName("updateStudent copies the new values onto the existing student and saves it")
    void updateStudent_success() {
        Student changes = new Student(null, "Raja Updated", "raja.new@example.com", "Data Science");
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        Student result = studentService.updateStudent(1L, changes);

        assertEquals("Raja Updated", result.getName());
        assertEquals("raja.new@example.com", result.getEmail());
        assertEquals("Data Science", result.getCourse());

        ArgumentCaptor<Student> captor = ArgumentCaptor.forClass(Student.class);
        verify(studentRepository).save(captor.capture());
        assertEquals(1L, captor.getValue().getId());   // id must stay the same
    }

    @Test
    @DisplayName("updateStudent throws 404 when the id is missing")
    void updateStudent_notFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> studentService.updateStudent(99L, student));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(studentRepository, never()).save(any(Student.class));
    }

    // ---------- deleteStudent ----------

    @Test
    @DisplayName("deleteStudent deletes the student when the id exists")
    void deleteStudent_success() {
        when(studentRepository.existsById(1L)).thenReturn(true);

        studentService.deleteStudent(1L);

        verify(studentRepository).deleteById(1L);
    }

    @Test
    @DisplayName("deleteStudent throws 404 and never deletes when the id is missing")
    void deleteStudent_notFound() {
        when(studentRepository.existsById(99L)).thenReturn(false);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> studentService.deleteStudent(99L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(studentRepository, never()).deleteById(any());
    }
}