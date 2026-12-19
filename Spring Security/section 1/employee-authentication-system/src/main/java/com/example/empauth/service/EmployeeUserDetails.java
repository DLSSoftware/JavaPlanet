package com.example.empauth.service;

import com.example.empauth.entity.Employee;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Our own UserDetails: it adapts the Employee database record into the
 * object that Spring Security understands. Spring Security reads the
 * username, password, authorities and the four account-status flags from it.
 */
public class EmployeeUserDetails implements UserDetails {

    private final Employee employee;

    public EmployeeUserDetails(Employee employee) {
        this.employee = employee;
    }

    // Gives controllers access to extra details (name, email, department)
    public Employee getEmployee() {
        return employee;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + employee.getRole()));
    }

    @Override
    public String getPassword() {
        return employee.getPassword();   // BCrypt hash stored in MySQL
    }

    @Override
    public String getUsername() {
        return employee.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return !employee.isAccountExpired();
    }

    @Override
    public boolean isAccountNonLocked() {
        return !employee.isAccountLocked();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return !employee.isCredentialsExpired();
    }

    @Override
    public boolean isEnabled() {
        return employee.isEnabled();
    }
}
