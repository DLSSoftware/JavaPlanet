package com.example.university.controller;

import com.example.university.entity.UserAccount;
import com.example.university.service.UserAccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Any logged-in user may call this URL, but UserAccountService.getProfile()
 * (@PreAuthorize) decides whose profile the caller may actually read.
 */
@RestController
@RequestMapping("/api/profiles")
public class ProfileController {

    private final UserAccountService userAccountService;

    public ProfileController(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    @GetMapping("/{username}")
    public ResponseEntity<UserAccount> profile(@PathVariable String username) {
        return userAccountService.getProfile(username)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
