package com.example.hospital;

import com.example.hospital.entity.AppUser;
import com.example.hospital.entity.Patient;
import com.example.hospital.repository.AppUserRepository;
import com.example.hospital.repository.PatientRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@SpringBootApplication
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true, jsr250Enabled = true)
public class HospitalApplication {

    public static void main(String[] args) {
        SpringApplication.run(HospitalApplication.class, args);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // URL level: every request needs a login; method level rules decide the rest
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
            .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    // Sample users and patients, inserted only when the tables are empty
    @Bean
    public CommandLineRunner seedData(AppUserRepository users, PatientRepository patients,
                                      PasswordEncoder encoder) {
        return args -> {
            if (users.count() == 0) {
                users.save(new AppUser("admin", encoder.encode("admin123"), "ADMIN", "Hospital Administrator"));
                users.save(new AppUser("dr.rao", encoder.encode("doctor123"), "DOCTOR", "Dr. Rao"));
                users.save(new AppUser("dr.mehta", encoder.encode("doctor123"), "DOCTOR", "Dr. Mehta"));
                users.save(new AppUser("nurse.anita", encoder.encode("nurse123"), "NURSE", "Nurse Anita"));
            }
            if (patients.count() == 0) {
                patients.save(new Patient("Ravi Kumar", 45, "Male", "Cardiology", "Hypertension", "dr.rao"));
                patients.save(new Patient("Sita Devi", 32, "Female", "Neurology", "Migraine", "dr.mehta"));
                patients.save(new Patient("Arjun Reddy", 58, "Male", "Cardiology", "Angina", "dr.rao"));
            }
        };
    }
}
