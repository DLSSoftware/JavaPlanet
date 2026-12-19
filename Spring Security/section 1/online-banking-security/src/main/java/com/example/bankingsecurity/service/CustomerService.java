package com.example.bankingsecurity.service;

import com.example.bankingsecurity.entity.Customer;
import com.example.bankingsecurity.repository.CustomerRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Handles customer registration and tells Spring Security
 * how to load a customer from the database during login.
 */
@Service
public class CustomerService implements UserDetailsService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerService(CustomerRepository customerRepository, PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Customer register(Customer customer) {
        if (isBlank(customer.getFullName()) || isBlank(customer.getUsername())
                || isBlank(customer.getPassword()) || isBlank(customer.getEmail())) {
            throw new IllegalArgumentException("fullName, username, password and email are required");
        }
        if (customerRepository.existsByUsername(customer.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (customerRepository.existsByEmail(customer.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }

        customer.setId(null);
        customer.setPassword(passwordEncoder.encode(customer.getPassword()));
        customer.setRole("CUSTOMER");
        customer.setAccountNumber("ACC" + ThreadLocalRandom.current().nextLong(1_000_000_000L, 9_999_999_999L));
        customer.setBalance(new BigDecimal("10000.00"));
        return customerRepository.save(customer);
    }

    public Customer getByUsername(String username) {
        return customerRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Customer not found: " + username));
    }

    // Called by Spring Security whenever a customer tries to log in
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Customer customer = getByUsername(username);
        return User.withUsername(customer.getUsername())
                .password(customer.getPassword())
                .roles(customer.getRole())
                .build();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
