package com.example.bankportal.service;

import com.example.bankportal.entity.BankUser;
import com.example.bankportal.repository.BankUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class BankUserService implements UserDetailsService {

    private final BankUserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public BankUserService(BankUserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        BankUser user = repository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRole())
                .disabled(!user.isEnabled())
                .build();
    }

    public void createDefaultUsers() {
        seed("Customer One", "customer1", "cust123", "CUSTOMER");
        seed("Customer Two", "customer2", "cust456", "CUSTOMER");
        seed("Teller One", "teller1", "teller123", "TELLER");
        seed("Manager One", "manager1", "manager123", "MANAGER");
    }

    private void seed(String fullName, String username, String password, String role) {
        if (!repository.existsByUsername(username)) {
            repository.save(new BankUser(fullName, username, passwordEncoder.encode(password), role));
        }
    }
}
