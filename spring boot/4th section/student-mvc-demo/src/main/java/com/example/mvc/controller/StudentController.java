package com.example.mvc.controller;

import com.example.mvc.entity.Student;
import com.example.mvc.service.StudentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

// @Controller (not @RestController): methods return VIEW NAMES, not JSON
@Controller
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    // GET / -> redirect to the list page
    @GetMapping("/")
    public String home() {
        return "redirect:/students";
    }

    // GET /students -> put data in the Model, return view name "students" (templates/students.html)
    @GetMapping("/students")
    public String list(Model model) {
        model.addAttribute("students", service.findAll());
        return "students";
    }

    // GET /students/new -> show an empty form (templates/student-form.html)
    @GetMapping("/students/new")
    public String showForm(Model model) {
        model.addAttribute("student", new Student());
        return "student-form";
    }

    // POST /students -> form fields are bound to the Student object automatically
    @PostMapping("/students")
    public String create(@ModelAttribute Student student) {
        service.save(student);
        return "redirect:/students";   // Post-Redirect-Get: avoids duplicate submit on refresh
    }

    // POST /students/{id}/delete
    @PostMapping("/students/{id}/delete")
    public String delete(@PathVariable Long id) {
        service.delete(id);
        return "redirect:/students";
    }
}
