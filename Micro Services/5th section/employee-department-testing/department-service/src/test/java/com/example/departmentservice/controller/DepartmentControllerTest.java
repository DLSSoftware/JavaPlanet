package com.example.departmentservice.controller;

import com.example.departmentservice.entity.Department;
import com.example.departmentservice.service.DepartmentService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Web-layer test: only the controller is loaded, the service is a mock (no database). */
@WebMvcTest(DepartmentController.class)
class DepartmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DepartmentService departmentService;

    private Department department(Long id, String name, String location) {
        Department department = new Department(name, location);
        department.setId(id);
        return department;
    }

    @Test
    void createDepartment_returns201() throws Exception {
        when(departmentService.createDepartment(any(Department.class)))
                .thenReturn(department(1L, "Engineering", "Hyderabad"));

        mockMvc.perform(post("/api/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new Department("Engineering", "Hyderabad"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Engineering"));
    }

    @Test
    void getAllDepartments_returnsList() throws Exception {
        when(departmentService.getAllDepartments()).thenReturn(List.of(
                department(1L, "Engineering", "Hyderabad"),
                department(2L, "HR", "Bengaluru")));

        mockMvc.perform(get("/api/departments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].name").value("HR"));
    }

    @Test
    void getDepartmentById_returns200() throws Exception {
        when(departmentService.getDepartmentById(1L)).thenReturn(department(1L, "Engineering", "Hyderabad"));

        mockMvc.perform(get("/api/departments/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location").value("Hyderabad"));
    }

    @Test
    void getDepartmentById_notFound_returns404() throws Exception {
        when(departmentService.getDepartmentById(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Department not found: 99"));

        mockMvc.perform(get("/api/departments/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteDepartment_returns204() throws Exception {
        mockMvc.perform(delete("/api/departments/1"))
                .andExpect(status().isNoContent());
    }
}
