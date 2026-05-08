package com.designet.monitoring.users;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class UserSeeder implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.admin.email}")
    private String adminEmail;

    @Value("${app.seed.admin.password}")
    private String adminPassword;

    @Value("${app.seed.admin.fullName}")
    private String adminFullName;

    public UserSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        String adminEmailLower = adminEmail.toLowerCase().trim();
        if (userRepository.findByEmail(adminEmailLower).isEmpty()) {
            User admin = new User();
            admin.setEmail(adminEmailLower);
            admin.setFullName(adminFullName);
            admin.setPasswordHash(passwordEncoder.encode(adminPassword));
            admin.setPasswordSetAt(Instant.now());
            admin.setEnabled(true);
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
            System.out.println("✓ Admin user created: " + adminEmail);
        } else {
            System.out.println("✓ Admin user already exists: " + adminEmail);
        }
    }
}
