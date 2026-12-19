package com.example.mockitodemo.service;

import com.example.mockitodemo.entity.Student;
import com.example.mockitodemo.repository.StudentRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

// Pure unit test: no Spring context, no database. Only StudentService is real.
@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;      // fake repository

    @InjectMocks
    private StudentService studentService;            // real service, mock injected into it

    @Test
    @DisplayName("addStudent saves a student when the email is new")
    void addStudent_success() {
        Student input = new Student(null, "Ravi", "ravi@mail.com", "CSE");
        Student saved = new Student(1L, "Ravi", "ravi@mail.com", "CSE");

        when(studentRepository.findByEmail("ravi@mail.com")).thenReturn(Optional.empty());
        when(studentRepository.save(any(Student.class))).thenReturn(saved);

        Student result = studentService.addStudent(input);

        assertEquals(1L, result.getId());
        assertEquals("Ravi", result.getName());
        verify(studentRepository, times(1)).save(input);
    }

    @Test
    @DisplayName("addStudent passes the correct object to the repository (ArgumentCaptor)")
    void addStudent_capturesSavedObject() {
        Student input = new Student(null, "Sita", "sita@mail.com", "ECE");

        when(studentRepository.findByEmail("sita@mail.com")).thenReturn(Optional.empty());
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        studentService.addStudent(input);

        ArgumentCaptor<Student> captor = ArgumentCaptor.forClass(Student.class);
        verify(studentRepository).save(captor.capture());
        assertEquals("ECE", captor.getValue().getDepartment());
    }

    @Test
    @DisplayName("addStudent throws 409 and never saves when the email already exists")
    void addStudent_duplicateEmail() {
        Student input = new Student(null, "Ravi", "ravi@mail.com", "CSE");
        Student existing = new Student(5L, "Ravi K", "ravi@mail.com", "IT");

        when(studentRepository.findByEmail("ravi@mail.com")).thenReturn(Optional.of(existing));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> studentService.addStudent(input));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    @DisplayName("getAllStudents returns the list given by the repository")
    void getAllStudents() {
        List<Student> students = List.of(
                new Student(1L, "Ravi", "ravi@mail.com", "CSE"),
                new Student(2L, "Sita", "sita@mail.com", "ECE"));

        when(studentRepository.findAll()).thenReturn(students);

        List<Student> result = studentService.getAllStudents();

        assertEquals(2, result.size());
        verify(studentRepository).findAll();
    }

    @Test
    @DisplayName("getStudentById returns the student when found")
    void getStudentById_found() {
        Student student = new Student(1L, "Ravi", "ravi@mail.com", "CSE");

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        Student result = studentService.getStudentById(1L);

        assertEquals("Ravi", result.getName());
    }

    @Test
    @DisplayName("getStudentById throws 404 when not found")
    void getStudentById_notFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> studentService.getStudentById(99L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    @DisplayName("deleteStudent deletes when the student exists")
    void deleteStudent_success() {
        when(studentRepository.existsById(1L)).thenReturn(true);

        studentService.deleteStudent(1L);

        verify(studentRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("deleteStudent throws 404 and never deletes when student is missing")
    void deleteStudent_notFound() {
        when(studentRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResponseStatusException.class, () -> studentService.deleteStudent(99L));

        verify(studentRepository, never()).deleteById(anyLong());
    }
}
