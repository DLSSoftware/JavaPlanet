package com.example.employeeservice.repository;

import com.example.employeeservice.entity.Employee;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Test
    void findByEmail_returnsSavedEmployee() {
        employeeRepository.save(new Employee("Ravi Kumar", "ravi.repo@example.com", "Developer", 1L));

        var found = employeeRepository.findByEmail("ravi.repo@example.com");

        assertTrue(found.isPresent());
        assertEquals("Ravi Kumar", found.get().getName());
    }

    @Test
    void existsByEmail_trueWhenPresentFalseWhenAbsent() {
        employeeRepository.save(new Employee("Sita Devi", "sita.repo@example.com", "Tester", 2L));

        assertTrue(employeeRepository.existsByEmail("sita.repo@example.com"));
        assertFalse(employeeRepository.existsByEmail("nobody@example.com"));
    }

    @Test
    void findByDepartmentId_returnsOnlyThatDepartment() {
        employeeRepository.save(new Employee("A One", "a.one@example.com", "Developer", 7L));
        employeeRepository.save(new Employee("B Two", "b.two@example.com", "Developer", 7L));
        employeeRepository.save(new Employee("C Three", "c.three@example.com", "Developer", 8L));

        List<Employee> employees = employeeRepository.findByDepartmentId(7L);

        assertEquals(2, employees.size());
    }
}
