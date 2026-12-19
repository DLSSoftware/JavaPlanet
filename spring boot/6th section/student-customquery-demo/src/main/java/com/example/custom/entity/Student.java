package com.example.custom.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true)
    private String email;

    private String department;
    private int age;
    private int marks;      // out of 100

    public Student() {}

    public Student(String name, String email, String department, int age, int marks) {
        this.name = name;
        this.email = email;
        this.department = department;
        this.age = age;
        this.marks = marks;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public int getMarks() { return marks; }
    public void setMarks(int marks) { this.marks = marks; }
}
