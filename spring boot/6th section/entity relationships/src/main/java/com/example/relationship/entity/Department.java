package com.example.relationship.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "departments")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    // ONE department has MANY students.
    // mappedBy = "department" -> the foreign key lives in the students table, owned by Student.department
    // cascade = ALL           -> saving or deleting a department also saves or deletes its students
    // orphanRemoval = true    -> a student removed from this list is deleted from the database
    @OneToMany(mappedBy = "department", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties("department")      // stops the endless loop department -> students -> department ...
    private List<Student> students = new ArrayList<>();

    public Department() {}

    public Department(String name) {
        this.name = name;
    }

    // Keeps BOTH sides of the relationship in sync
    public void addStudent(Student student) {
        students.add(student);
        student.setDepartment(this);
    }

    public void removeStudent(Student student) {
        students.remove(student);
        student.setDepartment(null);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<Student> getStudents() { return students; }

    // Used when a department is created from JSON that contains a "students" array
    public void setStudents(List<Student> newStudents) {
        this.students.clear();
        if (newStudents != null) {
            newStudents.forEach(this::addStudent);
        }
    }
}
