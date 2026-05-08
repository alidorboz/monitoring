package com.designet.monitoring.common;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.designet.monitoring.users.UserRepository;

@RestController
@RequestMapping("/api/v1")
public class DebugController {

    private final UserRepository userRepository;

    public DebugController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/debug/admin-exists")
    public Object checkAdmin() {
        var admin = userRepository.findByEmail("admin@cicd.com");
        return new Object() {
            public final boolean adminExists = admin.isPresent();
            public final String message = adminExists ? "Admin user found in database" : "Admin user NOT found in database";
            public final long totalUsers = userRepository.count();
        };
    }
}
