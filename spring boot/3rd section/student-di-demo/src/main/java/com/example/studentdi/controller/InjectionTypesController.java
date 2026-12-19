package com.example.studentdi.controller;

import com.example.studentdi.service.NotificationService;
import com.example.studentdi.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

// Shows all three injection styles side by side.
@RestController
@RequestMapping("/api/di")
public class InjectionTypesController {

    // 1) Constructor injection (recommended)
    private final StudentService studentService;

    // 2) Setter injection (for optional dependencies)
    private NotificationService setterInjected;

    // 3) Field injection (shortcut; discouraged - hard to test, hides dependencies)
    @Autowired
    @Qualifier("smsNotificationService")
    private NotificationService fieldInjected;

    public InjectionTypesController(StudentService studentService) {
        this.studentService = studentService;
    }

    @Autowired
    public void setSetterInjected(NotificationService setterInjected) {
        this.setterInjected = setterInjected;   // @Primary bean -> Email
    }

    // GET /api/di/types -> which concrete class Spring injected in each style
    @GetMapping("/types")
    public Map<String, String> types() {
        Map<String, String> result = new LinkedHashMap<>();
        result.put("constructorInjection (StudentService)", studentService.getClass().getSimpleName());
        result.put("setterInjection (NotificationService, @Primary)", setterInjected.getClass().getSimpleName());
        result.put("fieldInjection (NotificationService, @Qualifier sms)", fieldInjected.getClass().getSimpleName());
        return result;
    }

    // POST /api/di/notify -> uses the field-injected SMS bean
    @PostMapping("/notify")
    public Map<String, String> notify(@RequestBody Map<String, String> body) {
        String result = fieldInjected.notifyStudent(body.get("email"), body.get("message"));
        return Map.of("result", result);
    }
}
