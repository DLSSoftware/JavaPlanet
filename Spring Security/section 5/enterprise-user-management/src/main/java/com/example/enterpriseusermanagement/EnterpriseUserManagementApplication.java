package com.example.enterpriseusermanagement;

import com.example.enterpriseusermanagement.entity.AppUser;
import com.example.enterpriseusermanagement.entity.Permission;
import com.example.enterpriseusermanagement.entity.Role;
import com.example.enterpriseusermanagement.repository.AppUserRepository;
import com.example.enterpriseusermanagement.repository.PermissionRepository;
import com.example.enterpriseusermanagement.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.HashSet;

@SpringBootApplication
public class EnterpriseUserManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(EnterpriseUserManagementApplication.class, args);
    }

    /** Seeds default permissions, roles and users the first time the application starts. */
    @Bean
    CommandLineRunner seedData(PermissionRepository permissionRepository,
                               RoleRepository roleRepository,
                               AppUserRepository userRepository,
                               PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() > 0) {
                return;
            }

            Permission userRead = permissionRepository.save(new Permission("USER_READ"));
            Permission userCreate = permissionRepository.save(new Permission("USER_CREATE"));
            Permission userUpdate = permissionRepository.save(new Permission("USER_UPDATE"));
            Permission userDelete = permissionRepository.save(new Permission("USER_DELETE"));
            Permission roleManage = permissionRepository.save(new Permission("ROLE_MANAGE"));
            Permission reportView = permissionRepository.save(new Permission("REPORT_VIEW"));

            Role admin = new Role("ADMIN");
            admin.setPermissions(new HashSet<>(Arrays.asList(
                    userRead, userCreate, userUpdate, userDelete, roleManage, reportView)));
            admin = roleRepository.save(admin);

            Role manager = new Role("MANAGER");
            manager.setPermissions(new HashSet<>(Arrays.asList(userRead, userUpdate, reportView)));
            manager = roleRepository.save(manager);

            Role employee = new Role("EMPLOYEE");
            employee.setPermissions(new HashSet<>(Arrays.asList(reportView)));
            employee = roleRepository.save(employee);

            userRepository.save(buildUser("admin", "admin123", "System Admin", admin, passwordEncoder));
            userRepository.save(buildUser("manager", "manager123", "Team Manager", manager, passwordEncoder));
            userRepository.save(buildUser("employee", "employee123", "Normal Employee", employee, passwordEncoder));
        };
    }

    private AppUser buildUser(String username, String rawPassword, String fullName,
                              Role role, PasswordEncoder encoder) {
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPassword(encoder.encode(rawPassword));
        user.setFullName(fullName);
        user.setEnabled(true);
        user.getRoles().add(role);
        return user;
    }
}
