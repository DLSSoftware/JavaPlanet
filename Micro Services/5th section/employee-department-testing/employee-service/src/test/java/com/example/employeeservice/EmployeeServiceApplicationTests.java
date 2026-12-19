package com.example.employeeservice;

import com.example.employeeservice.service.DepartmentClient;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class EmployeeServiceApplicationTests {

    @MockBean
    private DepartmentClient departmentClient;

    @Test
    void contextLoads() {
    }
}
