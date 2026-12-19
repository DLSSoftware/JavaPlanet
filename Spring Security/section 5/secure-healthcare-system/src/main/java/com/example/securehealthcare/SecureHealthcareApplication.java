package com.example.securehealthcare;

import com.example.securehealthcare.entity.AppUser;
import com.example.securehealthcare.entity.PatientRecord;
import com.example.securehealthcare.repository.AppUserRepository;
import com.example.securehealthcare.repository.PatientRecordRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class SecureHealthcareApplication {

    public static void main(String[] args) {
        SpringApplication.run(SecureHealthcareApplication.class, args);
    }

    /** Seeds sample users and patient records the first time the application starts. */
    @Bean
    CommandLineRunner seedData(AppUserRepository userRepository,
                               PatientRecordRepository recordRepository,
                               PasswordEncoder encoder) {
        return args -> {
            if (userRepository.count() > 0) {
                return;
            }
            userRepository.save(buildUser("admin", "Admin@12345", "ADMIN", encoder));
            userRepository.save(buildUser("doctor", "Doctor@12345", "DOCTOR", encoder));
            userRepository.save(buildUser("patient1", "Patient@12345", "PATIENT", encoder));
            userRepository.save(buildUser("patient2", "Patient@12345", "PATIENT", encoder));

            recordRepository.save(buildRecord("patient1", "Anita Rao", "Type 2 Diabetes",
                    "Review blood sugar in 3 months"));
            recordRepository.save(buildRecord("patient2", "Suresh Kumar", "Hypertension",
                    "Reduce salt intake, follow up in 6 weeks"));
        };
    }

    private AppUser buildUser(String username, String rawPassword, String role, PasswordEncoder encoder) {
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPassword(encoder.encode(rawPassword));
        user.setRole(role);
        user.setEnabled(true);
        return user;
    }

    private PatientRecord buildRecord(String owner, String name, String diagnosis, String notes) {
        PatientRecord record = new PatientRecord();
        record.setOwnerUsername(owner);
        record.setPatientName(name);
        record.setDiagnosis(diagnosis);
        record.setNotes(notes);
        record.setCreatedBy("doctor");
        return record;
    }
}
