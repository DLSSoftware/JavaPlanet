package com.example.googlelogin.service;

import com.example.googlelogin.entity.LmsUser;
import com.example.googlelogin.repository.LmsUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Runs after Google confirms the user. Saves the user in MySQL and assigns
 * ROLE_FACULTY or ROLE_STUDENT.
 */
@Service
public class GoogleUserService implements OAuth2UserService<OidcUserRequest, OidcUser> {

    private final OidcUserService delegate = new OidcUserService();
    private final LmsUserRepository userRepository;

    @Value("${lms.faculty-emails:}")
    private String facultyEmails;

    public GoogleUserService(LmsUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = delegate.loadUser(userRequest);   // reads the Google profile

        if (!Boolean.TRUE.equals(oidcUser.getEmailVerified())) {
            throw new OAuth2AuthenticationException(new OAuth2Error("email_not_verified"),
                    "Google email is not verified");
        }

        String email = oidcUser.getEmail();
        LmsUser user = userRepository.findByEmail(email).orElseGet(LmsUser::new);
        user.setGoogleId(oidcUser.getSubject());
        user.setName(oidcUser.getFullName());
        user.setEmail(email);
        user.setPictureUrl(oidcUser.getPicture());
        user.setRole(isFaculty(email) ? "FACULTY" : "STUDENT");
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        Set<GrantedAuthority> authorities = new HashSet<>(oidcUser.getAuthorities());
        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole()));
        return new DefaultOidcUser(authorities, oidcUser.getIdToken(), oidcUser.getUserInfo());
    }

    private boolean isFaculty(String email) {
        return Arrays.stream(facultyEmails.split(","))
                .map(String::trim)
                .anyMatch(e -> e.equalsIgnoreCase(email));
    }
}
