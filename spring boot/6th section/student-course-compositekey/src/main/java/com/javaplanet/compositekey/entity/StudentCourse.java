package com.javaplanet.compositekey.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "student_course")
public class StudentCourse {

    // the primary key is the PAIR (student_id, course_id)
    @EmbeddedId
    private StudentCourseId id;

    // @MapsId reuses the key columns as the foreign keys
    @ManyToOne
    @MapsId("studentId")
    @JoinColumn(name = "student_id")
    private Student student;

    @ManyToOne
    @MapsId("courseId")
    @JoinColumn(name = "course_id")
    private Course course;

    private LocalDate enrolledDate;

    private String grade;

    public StudentCourse() {}

    public StudentCourseId getId() { return id; }
    public void setId(StudentCourseId id) { this.id = id; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }
    public LocalDate getEnrolledDate() { return enrolledDate; }
    public void setEnrolledDate(LocalDate enrolledDate) { this.enrolledDate = enrolledDate; }
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
}
