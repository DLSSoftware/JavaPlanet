package com.example.formbinding.controller;

import com.example.formbinding.entity.Student;
import com.example.formbinding.service.StudentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/students")
public class StudentController {

    private static final List<String> GENDERS = List.of("Male", "Female", "Other");
    private static final List<String> DEPARTMENTS = List.of("CSE", "ECE", "MECH", "CIVIL");
    private static final List<String> COURSES = List.of("Java", "Spring Boot", "SQL", "React", "Python");

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // Never let a form submit set the database id
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields("id");
    }

    // GET /students/register -> shows the empty form (an empty Student is bound to it)
    @GetMapping("/register")
    public String showForm(Model model) {
        model.addAttribute("student", new Student());
        model.addAttribute("genders", GENDERS);
        model.addAttribute("departments", DEPARTMENTS);
        model.addAttribute("courseOptions", COURSES);
        return "register";
    }

    // POST /students/register -> Spring fills the Student object from the submitted fields
    @PostMapping("/register")
    public String register(@ModelAttribute("student") Student student, RedirectAttributes redirectAttributes) {
        Student saved = studentService.register(student);
        redirectAttributes.addFlashAttribute("message",
                "Student '" + saved.getName() + "' registered successfully with id " + saved.getId());
        return "redirect:/students";
    }

    // POST /students/quick-register -> binding single fields with @RequestParam
    @PostMapping("/quick-register")
    @ResponseBody
    public Student quickRegister(@RequestParam String name,
                                 @RequestParam String email,
                                 @RequestParam(defaultValue = "CSE") String department) {
        Student student = new Student();
        student.setName(name);
        student.setEmail(email);
        student.setDepartment(department);
        return studentService.register(student);
    }

    // GET /students -> HTML table of registered students
    @GetMapping
    public String list(Model model) {
        model.addAttribute("students", studentService.getAll());
        return "students";
    }

    // GET /students/json -> same data as JSON (to verify binding in Postman / browser)
    @GetMapping("/json")
    @ResponseBody
    public List<Student> listJson() {
        return studentService.getAll();
    }
}
