package com.example.hospitalportal.controller;

import com.example.hospitalportal.service.StaffService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PortalController {

    private final StaffService staffService;

    public PortalController(StaffService staffService) {
        this.staffService = staffService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        model.addAttribute("staff", staffService.findByUsername(authentication.getName()));
        return "dashboard";
    }
}
