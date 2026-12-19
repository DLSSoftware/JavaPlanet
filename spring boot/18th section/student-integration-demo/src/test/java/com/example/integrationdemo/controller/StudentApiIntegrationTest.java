package com.example.integrationdemo.controller;

import com.example.integrationdemo.entity.Student;
import com.example.integrationdemo.repository.StudentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Full integration test: NOTHING is mocked.
// Request -> StudentController -> StudentService -> StudentRepository -> MySQL test database.
// @SpringBootTest loads the complete application context; MockMvc sends the requests.
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StudentApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private StudentRepository studentRepository;   // used only to check what really reached the database

    @BeforeEach
    void cleanDatabase() {
        studentRepository.deleteAll();
    }

    private MvcResult createStudent(String name, String email, String department) throws Exception {
        Student request = new Student(name, email, department);
        return mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();
    }

    private long idFrom(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    @DisplayName("POST /students saves the student in the database")
    void createStudent_savedInDatabase() throws Exception {
        MvcResult result = createStudent("Ravi Kumar", "ravi@mail.com", "CSE");

        long id = idFrom(result);
        assertTrue(studentRepository.existsById(id));
        assertEquals("ravi@mail.com", studentRepository.findById(id).orElseThrow().getEmail());
    }

    @Test
    @DisplayName("POST /students with an existing email returns 409 and saves nothing new")
    void createStudent_duplicateEmail() throws Exception {
        createStudent("Ravi Kumar", "ravi@mail.com", "CSE");

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new Student("Another", "ravi@mail.com", "IT"))))
                .andExpect(status().isConflict());

        assertEquals(1, studentRepository.count());
    }

    @Test
    @DisplayName("GET /students/{id} returns a student saved earlier")
    void getStudentById() throws Exception {
        long id = idFrom(createStudent("Sita Devi", "sita@mail.com", "ECE"));

        mockMvc.perform(get("/students/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Sita Devi"))
                .andExpect(jsonPath("$.department").value("ECE"));
    }

    @Test
    @DisplayName("GET /students/{id} returns 404 for an unknown id")
    void getStudentById_notFound() throws Exception {
        mockMvc.perform(get("/students/{id}", 99999L))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /students returns all saved students")
    void getAllStudents() throws Exception {
        createStudent("Ravi Kumar", "ravi@mail.com", "CSE");
        createStudent("Sita Devi", "sita@mail.com", "ECE");

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("GET /students/department/{department} filters by department")
    void getByDepartment() throws Exception {
        createStudent("Ravi Kumar", "ravi@mail.com", "CSE");
        createStudent("Anil Sharma", "anil@mail.com", "CSE");
        createStudent("Sita Devi", "sita@mail.com", "ECE");

        mockMvc.perform(get("/students/department/{department}", "CSE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("GET /students/search?name= searches by part of the name")
    void searchByName() throws Exception {
        createStudent("Ravi Kumar", "ravi@mail.com", "CSE");
        createStudent("Sita Devi", "sita@mail.com", "ECE");

        mockMvc.perform(get("/students/search").param("name", "KUMAR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Ravi Kumar"));
    }

    @Test
    @DisplayName("Complete workflow: create -> read -> update -> delete -> read again (404)")
    void completeWorkflow() throws Exception {
        // 1. create
        long id = idFrom(createStudent("Mohan", "mohan@mail.com", "IT"));

        // 2. read
        mockMvc.perform(get("/students/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mohan"));

        // 3. update
        mockMvc.perform(put("/students/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new Student("Mohan Reddy", "mohan@mail.com", "CSE"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mohan Reddy"))
                .andExpect(jsonPath("$.department").value("CSE"));
        assertEquals("Mohan Reddy", studentRepository.findById(id).orElseThrow().getName());

        // 4. delete
        mockMvc.perform(delete("/students/{id}", id))
                .andExpect(status().isOk())
                .andExpect(content().string("Student deleted with id: " + id));
        assertFalse(studentRepository.existsById(id));

        // 5. read again -> not found
        mockMvc.perform(get("/students/{id}", id))
                .andExpect(status().isNotFound());
    }
}
