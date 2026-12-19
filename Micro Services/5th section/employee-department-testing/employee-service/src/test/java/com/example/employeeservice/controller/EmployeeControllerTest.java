package com.example.employeeservice.controller;

import com.example.employeeservice.entity.Employee;
import com.example.employeeservice.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmployeeService employeeService;

    private Employee employee(Long id, String name, String email, Long departmentId) {
        Employee employee = new Employee(name, email, "Developer", departmentId);
        employee.setId(id);
        return employee;
    }

    @Test
    void createEmployee_returns201() throws Exception {
        when(employeeService.createEmployee(any(Employee.class)))
                .thenReturn(employee(10L, "Ravi Kumar", "ravi@example.com", 1L));

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new Employee("Ravi Kumar", "ravi@example.com", "Developer", 1L))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.departmentId").value(1));
    }

    @Test
    void createEmployee_unknownDepartment_returns400() throws Exception {
        when(employeeService.createEmployee(any(Employee.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Department not found: 99"));

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new Employee("Ravi Kumar", "ravi@example.com", "Developer", 99L))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getEmployeeById_returns200() throws Exception {
        when(employeeService.getEmployeeById(10L))
                .thenReturn(employee(10L, "Ravi Kumar", "ravi@example.com", 1L));

        mockMvc.perform(get("/api/employees/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ravi@example.com"));
    }

    @Test
    void getEmployeeById_notFound_returns404() throws Exception {
        when(employeeService.getEmployeeById(5L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found: 5"));

        mockMvc.perform(get("/api/employees/5"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getEmployeesByDepartment_returnsList() throws Exception {
        when(employeeService.getEmployeesByDepartment(1L)).thenReturn(List.of(
                employee(10L, "Ravi Kumar", "ravi@example.com", 1L),
                employee(11L, "Sita Devi", "sita@example.com", 1L)));

        mockMvc.perform(get("/api/employees/department/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].name").value("Sita Devi"));
    }
}
