package com.example.branchlogin.service;

import com.example.branchlogin.entity.Branch;
import com.example.branchlogin.entity.Employee;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Custom provider: username + password + branch code.
 * The branch code arrives in authentication.getDetails().
 */
@Component
public class BranchAuthenticationProvider implements AuthenticationProvider {

    private final EmployeeService employeeService;
    private final PasswordEncoder passwordEncoder;

    public BranchAuthenticationProvider(EmployeeService employeeService, PasswordEncoder passwordEncoder) {
        this.employeeService = employeeService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String username = authentication.getName();
        String rawPassword = String.valueOf(authentication.getCredentials());
        String branchCode = authentication.getDetails() == null ? "" : authentication.getDetails().toString();

        Employee employee = employeeService.findEmployee(username)
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

        // Rule 1: a locked account cannot log in
        if (employee.isLocked()) {
            throw new LockedException("Account is locked. Ask your branch manager to unlock it");
        }

        // Rule 2: password check, wrong attempts are counted per branch limit
        if (!passwordEncoder.matches(rawPassword, employee.getPassword())) {
            employeeService.recordFailedAttempt(username);
            throw new BadCredentialsException("Invalid username or password");
        }

        // Rule 3: the branch must exist and be active
        Branch branch = employeeService.findBranch(branchCode)
                .orElseThrow(() -> new BadCredentialsException("Unknown branch: " + branchCode));
        if (!branch.isActive()) {
            throw new DisabledException("Branch is inactive: " + branchCode);
        }

        // Rule 4: the employee can log in only to his own branch
        if (!employee.getBranchCode().equals(branch.getBranchCode())) {
            throw new BadCredentialsException("Employee does not belong to branch " + branchCode);
        }

        employeeService.resetFailedAttempts(username);

        UsernamePasswordAuthenticationToken result = new UsernamePasswordAuthenticationToken(
                username, null, List.of(new SimpleGrantedAuthority("ROLE_" + employee.getRole())));
        result.setDetails(branchCode);
        return result;
    }

    // This provider handles username/password tokens
    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
