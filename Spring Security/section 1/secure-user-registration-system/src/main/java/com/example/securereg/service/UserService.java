package com.example.securereg.service;

import com.example.securereg.entity.AppUser;
import com.example.securereg.repository.AppUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsPasswordService;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * All password work happens here:
 *   encode()  -> turn a raw password into a BCrypt hash (registration, password change)
 *   matches() -> check a raw password against the stored hash (login, password change)
 */
@Service
public class UserService implements UserDetailsService, UserDetailsPasswordService {

    // at least one lowercase, one uppercase, one digit, one special character, minimum 8 characters
    private static final Pattern STRONG_PASSWORD =
            Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$");

    // BCrypt only uses the first 72 bytes of a password
    private static final int BCRYPT_MAX_BYTES = 72;

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ---------------- REGISTRATION: store the hash, never the password ----------------

    public AppUser register(AppUser user) {
        if (isBlank(user.getFullName()) || isBlank(user.getUsername())
                || isBlank(user.getEmail()) || isBlank(user.getPassword())) {
            throw new IllegalArgumentException("fullName, username, email and password are required");
        }
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }
        validatePassword(user.getPassword());

        user.setId(null);
        user.setPassword(passwordEncoder.encode(user.getPassword()));   // BCrypt hash with random salt
        return userRepository.save(user);
    }

    // ---------------- VERIFICATION: matches() compares raw password with the stored hash ----------------

    // Returns empty if the login failed, otherwise true when the old hash was upgraded to the current cost
    public Optional<Boolean> verifyLogin(String username, String rawPassword) {
        if (isBlank(username) || isBlank(rawPassword)) {
            return Optional.empty();
        }
        return userRepository.findByUsername(username)
                .filter(user -> passwordEncoder.matches(rawPassword, user.getPassword()))
                .map(user -> {
                    boolean upgrade = passwordEncoder.upgradeEncoding(user.getPassword());
                    if (upgrade) {
                        user.setPassword(passwordEncoder.encode(rawPassword));   // re-hash with the stronger cost
                        userRepository.save(user);
                    }
                    return upgrade;
                });
    }

    public void changePassword(String username, String currentPassword, String newPassword) {
        AppUser user = getByUsername(username);
        if (isBlank(currentPassword) || isBlank(newPassword)) {
            throw new IllegalArgumentException("currentPassword and newPassword are required");
        }
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new IllegalArgumentException("New password must be different from the current password");
        }
        validatePassword(newPassword);

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    // ---------------- HASH DEMO: same password, different hash every time (random salt) ----------------

    public Map<String, Object> hashDemo(String rawPassword) {
        if (isBlank(rawPassword)) {
            throw new IllegalArgumentException("password is required");
        }
        checkLength(rawPassword);

        String hash1 = passwordEncoder.encode(rawPassword);
        String hash2 = passwordEncoder.encode(rawPassword);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("hash1", hash1);
        result.put("hash2", hash2);
        result.put("hashesAreEqual", hash1.equals(hash2));
        result.put("hash1Matches", passwordEncoder.matches(rawPassword, hash1));
        result.put("hash2Matches", passwordEncoder.matches(rawPassword, hash2));
        result.put("wrongPasswordMatches", passwordEncoder.matches(rawPassword + "x", hash1));
        result.put("algorithmVersion", hash1.substring(0, 3));
        result.put("costFactor", Integer.parseInt(hash1.substring(4, 6)));
        result.put("saltPart", hash1.substring(7, 29));
        result.put("hashPart", hash1.substring(29));
        return result;
    }

    // ---------------- PROFILE ----------------

    public Map<String, Object> getProfile(String username) {
        AppUser user = getByUsername(username);
        String hash = user.getPassword();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("username", user.getUsername());
        result.put("fullName", user.getFullName());
        result.put("email", user.getEmail());
        result.put("hashAlgorithm", hash.substring(0, 3));
        result.put("hashCost", Integer.parseInt(hash.substring(4, 6)));
        result.put("hashLength", hash.length());
        return result;
    }

    public AppUser getByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    // ---------------- Spring Security integration ----------------

    // Spring Security calls this on every HTTP Basic login, then runs matches() itself
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser user = getByUsername(username);
        return User.withUsername(user.getUsername())
                .password(user.getPassword())
                .roles("USER")
                .build();
    }

    // Spring Security calls this after a successful login when the stored hash uses an older, weaker
    // cost than the current setting. "newPassword" is already the new BCrypt hash.
    @Override
    public UserDetails updatePassword(UserDetails user, String newPassword) {
        AppUser appUser = getByUsername(user.getUsername());
        appUser.setPassword(newPassword);
        userRepository.save(appUser);
        return User.withUserDetails(user).password(newPassword).build();
    }

    // ---------------- helpers ----------------

    private void validatePassword(String password) {
        checkLength(password);
        if (!STRONG_PASSWORD.matcher(password).matches()) {
            throw new IllegalArgumentException(
                    "Password must be at least 8 characters and contain an uppercase letter, "
                  + "a lowercase letter, a digit and a special character");
        }
    }

    private void checkLength(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
            throw new IllegalArgumentException("Password must not be longer than 72 bytes (BCrypt limit)");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
