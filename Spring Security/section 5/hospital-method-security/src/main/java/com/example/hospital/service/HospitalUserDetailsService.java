package com.example.hospital.service;

import com.example.hospital.entity.AppUser;
import com.example.hospital.repository.AppUserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class HospitalUserDetailsService implements UserDetailsService {

    private final AppUserRepository userRepository;

    public HospitalUserDetailsService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser appUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        List<GrantedAuthority> authorities = new ArrayList<>();
        // role-based authority, e.g. ROLE_DOCTOR
        authorities.add(new SimpleGrantedAuthority("ROLE_" + appUser.getRole()));
        // fine-grained permission, only administrators may delete patient records
        if ("ADMIN".equals(appUser.getRole())) {
            authorities.add(new SimpleGrantedAuthority("PATIENT_DELETE"));
        }

        return new org.springframework.security.core.userdetails.User(
                appUser.getUsername(), appUser.getPassword(), authorities);
    }
}
