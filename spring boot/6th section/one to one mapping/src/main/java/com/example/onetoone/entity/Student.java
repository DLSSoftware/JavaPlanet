package com.example.onetoone.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    // ONE student has exactly ONE profile.
    // @JoinColumn  -> creates the foreign key column profile_id in the students table (Student OWNS the relationship)
    // unique = true -> no two students can share the same profile (this is what makes it one-to-one)
    // cascade = ALL -> saving or deleting a student also saves or deletes its profile
    // orphanRemoval -> a profile removed from the student is deleted from the database
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "profile_id", unique = true)
    @JsonIgnoreProperties("student")          // avoids the loop student -> profile -> student
    private StudentProfile profile;

    public Student() {}

    public Student(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public StudentProfile getProfile() { return profile; }

    // Sets BOTH sides so they always agree in memory
    public void setProfile(StudentProfile profile) {
        this.profile = profile;
        if (profile != null) {
            profile.setStudent(this);
        }
    }
}
