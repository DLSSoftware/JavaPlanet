package com.example.googlelogin.service;

import com.example.googlelogin.entity.LmsUser;
import com.example.googlelogin.repository.LmsUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LmsUserService {

    private final LmsUserRepository userRepository;

    public LmsUserService(LmsUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public LmsUser findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "user_not_found"));
    }
}
