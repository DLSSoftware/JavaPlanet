package com.example.ldapdirectory;

import com.example.ldapdirectory.service.EmployeeService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.ldap.LdapBindAuthenticationManagerFactory;
import org.springframework.security.ldap.DefaultSpringSecurityContextSource;
import org.springframework.security.ldap.userdetails.DefaultLdapAuthoritiesPopulator;
import org.springframework.security.web.SecurityFilterChain;

@SpringBootApplication
public class LdapDirectoryApplication {

    public static void main(String[] args) {
        SpringApplication.run(LdapDirectoryApplication.class, args);
    }

    // Inserts the employee profiles into MySQL when the table is empty
    @Bean
    public CommandLineRunner seedEmployees(EmployeeService employeeService) {
        return args -> employeeService.seedEmployees();
    }

    // Connection to the LDAP directory (the base DN is part of the URL)
    @Bean
    public DefaultSpringSecurityContextSource contextSource(@Value("${app.ldap.url}") String ldapUrl) {
        return new DefaultSpringSecurityContextSource(ldapUrl);
    }

    // Authentication = LDAP bind with the user's DN; Authorization = LDAP groups become ROLE_xxx
    @Bean
    public AuthenticationManager ldapAuthenticationManager(
            DefaultSpringSecurityContextSource contextSource,
            @Value("${app.ldap.user-dn-pattern}") String userDnPattern,
            @Value("${app.ldap.group-search-base}") String groupSearchBase) {

        DefaultLdapAuthoritiesPopulator authorities =
                new DefaultLdapAuthoritiesPopulator(contextSource, groupSearchBase);
        authorities.setGroupSearchFilter("(uniqueMember={0})");   // groups that list this user as a member

        LdapBindAuthenticationManagerFactory factory = new LdapBindAuthenticationManagerFactory(contextSource);
        factory.setUserDnPatterns(userDnPattern);
        factory.setLdapAuthoritiesPopulator(authorities);
        return factory.createAuthenticationManager();
    }

    // URL rules. They are kept here so the project needs only the four packages.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   AuthenticationManager ldapAuthenticationManager) throws Exception {
        http
            .authenticationManager(ldapAuthenticationManager)
            .csrf(csrf -> csrf.disable())   // disabled only to keep Postman testing simple
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/hr/**").hasRole("HR_ADMIN")
                .requestMatchers("/api/manager/**").hasAnyRole("MANAGER", "HR_ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/**").hasRole("EMPLOYEE")
                .anyRequest().authenticated())
            .httpBasic(Customizer.withDefaults());
        return http.build();
    }
}
