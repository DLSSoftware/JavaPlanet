package com.example.validation.controller;

import com.example.validation.entity.Student;
import com.example.validation.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/students")
public class StudentController {

    private static final List<String> COURSES = List.of("Java", "Spring Boot", "SQL", "React", "Python");

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // Trim spaces and turn empty form text into null, so "required" messages show once
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields("id");
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    // ---------- HTML form ----------

    // GET /students/register
    @GetMapping("/register")
    public String showForm(Model model) {
        model.addAttribute("student", new Student());
        model.addAttribute("courseOptions", COURSES);
        return "register";
    }

    // POST /students/register  (@Valid runs the rules; errors land in BindingResult)
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("student") Student student,
                           BindingResult result,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("courseOptions", COURSES);
            return "register";   // show the form again with the error messages
        }
        Student saved = studentService.register(student);
        redirectAttributes.addFlashAttribute("message",
                "Student '" + saved.getName() + "' registered successfully with id " + saved.getId());
        return "redirect:/students";
    }

    // GET /students
    @GetMapping
    public String list(Model model) {
        model.addAttribute("students", studentService.getAll());
        return "students";
    }

    // ---------- JSON API (for Postman) ----------

    // POST /students/api  (@Valid on @RequestBody; failures throw MethodArgumentNotValidException)
    @PostMapping("/api")
    @ResponseBody
    public ResponseEntity<Student> createJson(@Valid @RequestBody Student student) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.register(student));
    }

    // GET /students/json
    @GetMapping("/json")
    @ResponseBody
    public List<Student> listJson() {
        return studentService.getAll();
    }

    // Turns validation failures of the JSON API into a clean 400 response: { field: message }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.merge(error.getField(), error.getDefaultMessage(),
                        (first, second) -> first + "; " + second));
        return ResponseEntity.badRequest().body(errors);
    }
}
