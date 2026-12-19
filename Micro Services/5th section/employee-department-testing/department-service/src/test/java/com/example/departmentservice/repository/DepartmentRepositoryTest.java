package com.example.departmentservice.repository;

import com.example.departmentservice.entity.Department;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Repository test: only JPA components are loaded and the real MySQL test database is used
 * (replace = NONE). Every test runs in a transaction that is rolled back afterwards.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class DepartmentRepositoryTest {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Test
    void saveAndFindByName_returnsSavedDepartment() {
        departmentRepository.save(new Department("Finance", "Mumbai"));

        var found = departmentRepository.findByName("Finance");

        assertTrue(found.isPresent());
        assertTrue(found.get().getId() != null);
        assertTrue("Mumbai".equals(found.get().getLocation()));
    }

    @Test
    void existsByName_trueWhenPresent() {
        departmentRepository.save(new Department("Legal", "Delhi"));

        assertTrue(departmentRepository.existsByName("Legal"));
    }

    @Test
    void existsByName_falseWhenAbsent() {
        assertFalse(departmentRepository.existsByName("Unknown Department"));
    }
}
