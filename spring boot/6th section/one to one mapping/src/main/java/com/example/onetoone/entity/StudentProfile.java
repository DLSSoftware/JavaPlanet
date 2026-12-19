package com.example.onetoone.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

@Entity
@Table(name = "student_profiles")
public class StudentProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 15)
    private String phone;

    @Column(length = 200)
    private String address;

    @Column(length = 50)
    private String city;

    // The other direction (bidirectional). mappedBy = "profile" means:
    // "the foreign key is already stored by Student.profile, do not create another one here".
    @OneToOne(mappedBy = "profile")
    @JsonIgnoreProperties("profile")
    private Student student;

    public StudentProfile() {}

    public StudentProfile(String phone, String address, String city) {
        this.phone = phone;
        this.address = address;
        this.city = city;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
}
