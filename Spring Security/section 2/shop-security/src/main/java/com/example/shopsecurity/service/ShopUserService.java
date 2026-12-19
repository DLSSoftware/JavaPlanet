package com.example.shopsecurity.service;

import com.example.shopsecurity.entity.ShopUser;
import com.example.shopsecurity.repository.ShopUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class ShopUserService implements UserDetailsService {

    private final ShopUserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public ShopUserService(ShopUserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        ShopUser user = repository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRole())
                .build();
    }

    public void createDefaultUsers() {
        seed("customer1", "cust123", "CUSTOMER");
        seed("admin", "admin123", "ADMIN");
    }

    private void seed(String username, String password, String role) {
        if (!repository.existsByUsername(username)) {
            repository.save(new ShopUser(username, passwordEncoder.encode(password), role));
        }
    }
}
