package com.example.employeeservice.service;

import com.example.employeeservice.entity.Employee;
import com.example.employeeservice.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Unit test: repository and DepartmentClient are Mockito mocks, so no database or network is needed. */
@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentClient departmentClient;

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void createEmployee_savesWhenDepartmentExists() {
        when(employeeRepository.existsByEmail("ravi@example.com")).thenReturn(false);
        when(departmentClient.departmentExists(1L)).thenReturn(true);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> {
            Employee employee = invocation.getArgument(0);
            employee.setId(10L);
            return employee;
        });

        Employee saved = employeeService.createEmployee(
                new Employee("Ravi Kumar", "ravi@example.com", "Developer", 1L));

        assertEquals(10L, saved.getId());
        assertEquals(1L, saved.getDepartmentId());
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    void createEmployee_duplicateEmail_throwsConflict() {
        when(employeeRepository.existsByEmail("ravi@example.com")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> employeeService.createEmployee(new Employee("Ravi Kumar", "ravi@example.com", "Developer", 1L)));

        assertEquals(409, ex.getStatusCode().value());
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void createEmployee_unknownDepartment_throwsBadRequest() {
        when(employeeRepository.existsByEmail("ravi@example.com")).thenReturn(false);
        when(departmentClient.departmentExists(99L)).thenReturn(false);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> employeeService.createEmployee(new Employee("Ravi Kumar", "ravi@example.com", "Developer", 99L)));

        assertEquals(400, ex.getStatusCode().value());
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void getEmployeeById_notFound_throws404() {
        when(employeeRepository.findById(5L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> employeeService.getEmployeeById(5L));

        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void getEmployeesByDepartment_returnsEmployees() {
        when(employeeRepository.findByDepartmentId(1L)).thenReturn(List.of(
                new Employee("Ravi Kumar", "ravi@example.com", "Developer", 1L),
                new Employee("Sita Devi", "sita@example.com", "Tester", 1L)));

        List<Employee> employees = employeeService.getEmployeesByDepartment(1L);

        assertEquals(2, employees.size());
    }

    @Test
    void deleteEmployee_removesExistingEmployee() {
        Employee employee = new Employee("Ravi Kumar", "ravi@example.com", "Developer", 1L);
        employee.setId(10L);
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(employee));

        employeeService.deleteEmployee(10L);

        verify(employeeRepository).delete(employee);
    }
}
