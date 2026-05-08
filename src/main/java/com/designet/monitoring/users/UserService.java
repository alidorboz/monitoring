package com.designet.monitoring.users;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.frontend.base-url:http://localhost:5173}")
    private String frontendBaseUrl;

    @Value("${app.invite.expiration-hours:48}")
    private long inviteExpirationHours;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Kept for the seed/admin bootstrap only. Public registration is removed from AuthController.
     */
    @Transactional
    public User register(String fullName, String email, String password, Role role) {
        if (userRepository.existsByEmail(normalizeEmail(email))) {
            throw new IllegalArgumentException("Email already used");
        }

        User u = new User();
        u.setFullName(fullName.trim());
        u.setEmail(normalizeEmail(email));
        u.setPasswordHash(passwordEncoder.encode(password));
        u.setPasswordSetAt(Instant.now());
        u.setRole(role);
        u.setEnabled(true);
        return userRepository.save(u);
    }

    @Transactional
    public AdminCreateUserResponse createUserByAdmin(AdminCreateUserRequest req) {
        String email = normalizeEmail(req.getEmail());
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already used");
        }

        String rawToken = generateToken();
        String tokenHash = sha256(rawToken);
        Instant expiresAt = Instant.now().plus(inviteExpirationHours, ChronoUnit.HOURS);

        User u = new User();
        u.setFullName(req.getFullName().trim());
        u.setEmail(email);
        u.setRole(req.getRole());
        u.setEnabled(req.getEnabled() == null || req.getEnabled());
        u.setPasswordHash(passwordEncoder.encode(generateToken()));
        u.setPasswordSetAt(null);
        u.setInvitedAt(Instant.now());
        u.setPasswordSetupTokenHash(tokenHash);
        u.setPasswordSetupExpiresAt(expiresAt);

        User saved = userRepository.save(u);
        String inviteLink = frontendBaseUrl.replaceAll("/$", "") + "/set-password?token=" + rawToken;
        return new AdminCreateUserResponse(saved, rawToken, inviteLink, expiresAt);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> listUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserResponse::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PasswordSetupValidationResponse validateInviteToken(String rawToken) {
        User user = findValidToken(rawToken);
        return new PasswordSetupValidationResponse(true, user);
    }

    @Transactional
    public UserResponse setupPassword(PasswordSetupRequest req) {
        User user = findValidToken(req.getToken());
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setPasswordSetAt(Instant.now());
        user.setPasswordSetupTokenHash(null);
        user.setPasswordSetupExpiresAt(null);
        user.setEnabled(true);
        return new UserResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse updateUser(String id, AdminUpdateUserRequest req) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (req.getFullName() != null && !req.getFullName().isBlank()) {
            user.setFullName(req.getFullName().trim());
        }
        if (req.getEmail() != null && !req.getEmail().isBlank()) {
            String email = normalizeEmail(req.getEmail());
            userRepository.findByEmail(email).ifPresent(existing -> {
                if (!existing.getId().equals(id)) {
                    throw new IllegalArgumentException("Email already used");
                }
            });
            user.setEmail(email);
        }
        if (req.getRole() != null) {
            user.setRole(req.getRole());
        }
        if (req.getEnabled() != null) {
            user.setEnabled(req.getEnabled());
        }

        return new UserResponse(userRepository.save(user));
    }

    @Transactional
    public AdminCreateUserResponse regenerateInvite(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        String rawToken = generateToken();
        Instant expiresAt = Instant.now().plus(inviteExpirationHours, ChronoUnit.HOURS);
        user.setPasswordSetupTokenHash(sha256(rawToken));
        user.setPasswordSetupExpiresAt(expiresAt);
        user.setInvitedAt(Instant.now());
        user.setPasswordHash(passwordEncoder.encode(generateToken()));
        user.setPasswordSetAt(null);

        User saved = userRepository.save(user);
        String inviteLink = frontendBaseUrl.replaceAll("/$", "") + "/set-password?token=" + rawToken;
        return new AdminCreateUserResponse(saved, rawToken, inviteLink, expiresAt);
    }

    public boolean checkPassword(User user, String rawPassword) {
        if (user == null || !user.isEnabled()) return false;
        if (user.getPasswordHash() == null || user.getPasswordSetAt() == null) return false;
        return passwordEncoder.matches(rawPassword, user.getPasswordHash());
    }

    private User findValidToken(String rawToken) {
        String tokenHash = sha256(rawToken);
        User user = userRepository.findByPasswordSetupTokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired invite token"));
        if (user.getPasswordSetupExpiresAt() == null || user.getPasswordSetupExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Invalid or expired invite token");
        }
        return user;
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.toLowerCase().trim();
    }

    private String generateToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Cannot hash token", e);
        }
    }
}
