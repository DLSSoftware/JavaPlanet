package com.example.repotestdemo.repository;

import com.example.repotestdemo.entity.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

// Loads only JPA components (entities + repositories) - no controller, no service.
// replace = NONE  -> use the real MySQL test database instead of an embedded one.
// "test" profile  -> loads src/test/resources/application-test.properties (studentdb_test).
// Each test runs in a transaction that is rolled back automatically, so tests stay independent.
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class StudentRepositoryTest {

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void setUp() {
        studentRepository.deleteAll();
        studentRepository.save(new Student("Ravi Kumar", "ravi@mail.com", "CSE"));
        studentRepository.save(new Student("Anil Sharma", "anil@mail.com", "CSE"));
        studentRepository.save(new Student("Sita Devi", "sita@mail.com", "ECE"));
    }

    @Test
    @DisplayName("save() stores a student and generates an id")
    void save() {
        Student saved = studentRepository.save(new Student("Mohan", "mohan@mail.com", "IT"));

        assertNotNull(saved.getId());
        assertEquals(4, studentRepository.count());
    }

    @Test
    @DisplayName("findById() returns the saved student")
    void findById() {
        Student saved = studentRepository.save(new Student("Mohan", "mohan@mail.com", "IT"));

        Optional<Student> found = studentRepository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("Mohan", found.get().getName());
    }

    @Test
    @DisplayName("findByEmail() returns the matching student")
    void findByEmail() {
        Optional<Student> found = studentRepository.findByEmail("sita@mail.com");

        assertTrue(found.isPresent());
        assertEquals("Sita Devi", found.get().getName());
    }

    @Test
    @DisplayName("findByEmail() returns empty for an unknown email")
    void findByEmail_notFound() {
        assertTrue(studentRepository.findByEmail("nobody@mail.com").isEmpty());
    }

    @Test
    @DisplayName("existsByEmail() is true for an existing email and false otherwise")
    void existsByEmail() {
        assertTrue(studentRepository.existsByEmail("ravi@mail.com"));
        assertFalse(studentRepository.existsByEmail("nobody@mail.com"));
    }

    @Test
    @DisplayName("findByDepartment() returns only students of that department")
    void findByDepartment() {
        List<Student> cse = studentRepository.findByDepartment("CSE");

        assertEquals(2, cse.size());
        assertTrue(cse.stream().allMatch(s -> s.getDepartment().equals("CSE")));
    }

    @Test
    @DisplayName("findByNameContainingIgnoreCase() searches by part of the name")
    void findByNameContainingIgnoreCase() {
        List<Student> result = studentRepository.findByNameContainingIgnoreCase("KUMAR");

        assertEquals(1, result.size());
        assertEquals("Ravi Kumar", result.get(0).getName());
    }

    @Test
    @DisplayName("custom @Query returns department students sorted by name")
    void findByDepartmentSortedByName() {
        List<Student> result = studentRepository.findByDepartmentSortedByName("CSE");

        assertEquals(2, result.size());
        assertEquals("Anil Sharma", result.get(0).getName());
        assertEquals("Ravi Kumar", result.get(1).getName());
    }

    @Test
    @DisplayName("deleteById() removes the student")
    void deleteById() {
        Student ravi = studentRepository.findByEmail("ravi@mail.com").orElseThrow();

        studentRepository.deleteById(ravi.getId());

        assertFalse(studentRepository.existsById(ravi.getId()));
        assertEquals(2, studentRepository.count());
    }

    @Test
    @DisplayName("saving a duplicate email violates the unique constraint")
    void duplicateEmail() {
        assertThrows(DataIntegrityViolationException.class, () ->
                studentRepository.saveAndFlush(new Student("Another", "ravi@mail.com", "IT")));
    }
}
