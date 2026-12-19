package com.example.mockmvcdemo.controller;

import com.example.mockmvcdemo.entity.Student;
import com.example.mockmvcdemo.service.StudentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Loads only the web layer (controller + MVC). No database, no server, no browser.
@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;                 // sends fake HTTP requests to the controller

    @Autowired
    private ObjectMapper objectMapper;       // converts Student <-> JSON

    @MockBean
    private StudentService studentService;   // controller's dependency is mocked

    @Test
    @DisplayName("POST /students returns 201 and the saved student")
    void addStudent() throws Exception {
        Student request = new Student(null, "Ravi", "ravi@mail.com", "CSE");
        Student saved = new Student(1L, "Ravi", "ravi@mail.com", "CSE");

        when(studentService.addStudent(any(Student.class))).thenReturn(saved);

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ravi"))
                .andExpect(jsonPath("$.email").value("ravi@mail.com"))
                .andExpect(jsonPath("$.department").value("CSE"));
    }

    @Test
    @DisplayName("POST /students returns 409 when the email already exists")
    void addStudent_duplicate() throws Exception {
        Student request = new Student(null, "Ravi", "ravi@mail.com", "CSE");

        when(studentService.addStudent(any(Student.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered"));

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("GET /students returns the list of students")
    void getAllStudents() throws Exception {
        when(studentService.getAllStudents()).thenReturn(List.of(
                new Student(1L, "Ravi", "ravi@mail.com", "CSE"),
                new Student(2L, "Sita", "sita@mail.com", "ECE")));

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Ravi"))
                .andExpect(jsonPath("$[1].name").value("Sita"));
    }

    @Test
    @DisplayName("GET /students/{id} returns the student when found")
    void getStudentById() throws Exception {
        when(studentService.getStudentById(1L))
                .thenReturn(new Student(1L, "Ravi", "ravi@mail.com", "CSE"));

        mockMvc.perform(get("/students/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ravi"));
    }

    @Test
    @DisplayName("GET /students/{id} returns 404 when not found")
    void getStudentById_notFound() throws Exception {
        when(studentService.getStudentById(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));

        mockMvc.perform(get("/students/{id}", 99L))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /students/{id} returns 200 and a confirmation message")
    void deleteStudent() throws Exception {
        mockMvc.perform(delete("/students/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(content().string("Student deleted with id: 1"));

        verify(studentService).deleteStudent(1L);
    }

    @Test
    @DisplayName("DELETE /students/{id} returns 404 when student is missing")
    void deleteStudent_notFound() throws Exception {
        org.mockito.Mockito.doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"))
                .when(studentService).deleteStudent(99L);

        mockMvc.perform(delete("/students/{id}", 99L))
                .andExpect(status().isNotFound());
    }
}
