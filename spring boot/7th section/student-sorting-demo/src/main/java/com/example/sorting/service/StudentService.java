package com.example.sorting.service;

import com.example.sorting.entity.Student;
import com.example.sorting.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class StudentService {

    // Only these fields may be sorted on (prevents errors and unexpected column access)
    private static final Set<String> ALLOWED_FIELDS =
            Set.of("id", "name", "age", "department", "registrationDate");

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student save(Student student) {
        return studentRepository.save(student);
    }

    public List<Student> saveAll(List<Student> students) {
        return studentRepository.saveAll(students);
    }

    // 1. Fixed sorting from the method name
    public List<Student> getAllSortedByNameAsc() {
        return studentRepository.findAllByOrderByNameAsc();
    }

    // 2. Single field, dynamic direction
    public List<Student> getAllSorted(String field, String direction) {
        validate(field);
        Sort sort = Sort.by(parseDirection(direction), field);
        return studentRepository.findAll(sort);
    }

    // 3. Multiple fields, each with its own direction: "department:asc,age:desc"
    public List<Student> getAllSortedByOrders(String orders) {
        List<Sort.Order> orderList = new ArrayList<>();
        for (String item : orders.split(",")) {
            String[] parts = item.trim().split(":");
            String field = parts[0].trim();
            validate(field);
            String direction = parts.length > 1 ? parts[1] : "asc";
            orderList.add(new Sort.Order(parseDirection(direction), field));
        }
        return studentRepository.findAll(Sort.by(orderList));
    }

    // 4. Sorting inside a derived query
    public List<Student> getByDepartmentSorted(String department, String field, String direction) {
        validate(field);
        return studentRepository.findByDepartment(department, Sort.by(parseDirection(direction), field));
    }

    // 5. Sorting combined with pagination
    public Page<Student> getOlderThan(Integer age, Pageable pageable) {
        pageable.getSort().forEach(order -> validate(order.getProperty()));
        return studentRepository.findByAgeGreaterThan(age, pageable);
    }

    private void validate(String field) {
        if (!ALLOWED_FIELDS.contains(field)) {
            throw new IllegalArgumentException(
                    "Cannot sort by '" + field + "'. Allowed fields: " + ALLOWED_FIELDS);
        }
    }

    private Sort.Direction parseDirection(String direction) {
        return Sort.Direction.fromOptionalString(direction).orElse(Sort.Direction.ASC);
    }
}
