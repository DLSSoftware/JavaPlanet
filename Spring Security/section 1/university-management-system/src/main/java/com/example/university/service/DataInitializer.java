package com.example.university.service;

import com.example.university.entity.Course;
import com.example.university.entity.UserAccount;
import com.example.university.repository.CourseRepository;
import com.example.university.repository.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates sample accounts (ADMIN, FACULTY, two STUDENTS) and two courses
 * the first time the application starts.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserAccountRepository userAccountRepository;
    private final CourseRepository courseRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserAccountRepository userAccountRepository, CourseRepository courseRepository,
                           PasswordEncoder passwordEncoder) {
        this.userAccountRepository = userAccountRepository;
        this.courseRepository = courseRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userAccountRepository.count() == 0) {
            userAccountRepository.save(user("Admin User", "admin", "Admin@123", "admin@university.edu", "Administration", "ADMIN"));
            userAccountRepository.save(user("Dr. Rao", "faculty", "Faculty@123", "rao@university.edu", "Computer Science", "FACULTY"));
            userAccountRepository.save(user("Sam Student", "student", "Student@123", "sam@university.edu", "Computer Science", "STUDENT"));
            userAccountRepository.save(user("Nina Student", "nina", "Nina@123", "nina@university.edu", "Computer Science", "STUDENT"));
        }
        if (courseRepository.count() == 0) {
            courseRepository.save(course("CS101", "Introduction to Programming", 4, "faculty"));
            courseRepository.save(course("CS201", "Data Structures", 4, "faculty"));
        }
    }

    private UserAccount user(String fullName, String username, String rawPassword,
                             String email, String department, String role) {
        UserAccount user = new UserAccount();
        user.setFullName(fullName);
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setEmail(email);
        user.setDepartment(department);
        user.setRole(role);
        return user;
    }

    private Course course(String code, String name, int credits, String facultyUsername) {
        Course course = new Course();
        course.setCode(code);
        course.setName(name);
        course.setCredits(credits);
        course.setFacultyUsername(facultyUsername);
        return course;
    }
}
