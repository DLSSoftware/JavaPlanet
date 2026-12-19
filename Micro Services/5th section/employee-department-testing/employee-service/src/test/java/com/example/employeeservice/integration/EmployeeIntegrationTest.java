package com.example.employeeservice.integration;

import com.example.employeeservice.entity.Employee;
import com.example.employeeservice.repository.EmployeeRepository;
import com.example.employeeservice.service.DepartmentClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test: Controller -> Service -> Repository -> real MySQL test database.
 * Only the call to the other microservice (DepartmentClient) is replaced with a mock.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EmployeeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EmployeeRepository employeeRepository;

    @MockBean
    private DepartmentClient departmentClient;

    @BeforeEach
    void cleanDatabase() {
        employeeRepository.deleteAll();
    }

    private String json(String name, String email, Long departmentId) throws Exception {
        return objectMapper.writeValueAsString(new Employee(name, email, "Developer", departmentId));
    }

    @Test
    void createEmployee_withExistingDepartment_savesToDatabase() throws Exception {
        when(departmentClient.departmentExists(1L)).thenReturn(true);

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Ravi Kumar", "ravi@example.com", 1L)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Ravi Kumar"));

        assertEquals(1, employeeRepository.count());
    }

    @Test
    void createEmployee_withUnknownDepartment_returns400AndSavesNothing() throws Exception {
        when(departmentClient.departmentExists(99L)).thenReturn(false);

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("Ravi Kumar", "ravi@example.com", 99L)))
                .andExpect(status().isBadRequest());

        assertEquals(0, employeeRepository.count());
    }

    @Test
    void createEmployee_duplicateEmail_returns409() throws Exception {
        when(departmentClient.departmentExists(1L)).thenReturn(true);
        String body = json("Ravi Kumar", "ravi@example.com", 1L);

        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());

        assertEquals(1, employeeRepository.count());
    }

    @Test
    void getEmployeesByDepartment_returnsOnlyMatchingEmployees() throws Exception {
        employeeRepository.save(new Employee("Ravi Kumar", "ravi@example.com", "Developer", 1L));
        employeeRepository.save(new Employee("Sita Devi", "sita@example.com", "Tester", 1L));
        employeeRepository.save(new Employee("Arun Rao", "arun@example.com", "Manager", 2L));

        mockMvc.perform(get("/api/employees/department/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}
