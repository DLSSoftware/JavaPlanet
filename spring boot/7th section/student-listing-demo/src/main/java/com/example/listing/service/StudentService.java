package com.example.listing.service;

import com.example.listing.entity.Student;
import com.example.listing.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class StudentService {

    // Only these fields may be used for sorting
    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("id", "name", "email", "department", "age", "registrationDate");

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

    public Map<String, Object> listStudents(String keyword, String department, Pageable pageable) {
        // 1. Validate sort fields
        pageable.getSort().forEach(order -> {
            if (!ALLOWED_SORT_FIELDS.contains(order.getProperty())) {
                throw new IllegalArgumentException("Cannot sort by '" + order.getProperty()
                        + "'. Allowed fields: " + ALLOWED_SORT_FIELDS);
            }
        });

        // 2. Search + sort + paginate
        Page<Student> page = studentRepository.searchStudents(clean(keyword), clean(department), pageable);

        // 3. Build a simple response
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("content", page.getContent());
        response.put("currentPage", page.getNumber());
        response.put("pageSize", page.getSize());
        response.put("totalElements", page.getTotalElements());
        response.put("totalPages", page.getTotalPages());
        response.put("hasNext", page.hasNext());
        response.put("hasPrevious", page.hasPrevious());
        response.put("sortedBy", page.getSort().isSorted()
                ? page.getSort().stream()
                        .map(o -> o.getProperty() + " " + o.getDirection())
                        .collect(Collectors.toList())
                : "unsorted");
        return response;
    }

    private String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
