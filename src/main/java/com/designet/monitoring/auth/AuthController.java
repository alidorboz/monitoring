package com.designet.monitoring.auth;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.designet.monitoring.common.ApiPaths;
import com.designet.monitoring.security.jwt.JwtService;
import com.designet.monitoring.users.PasswordSetupRequest;
import com.designet.monitoring.users.PasswordSetupValidationResponse;
import com.designet.monitoring.users.User;
import com.designet.monitoring.users.UserRepository;
import com.designet.monitoring.users.UserResponse;
import com.designet.monitoring.users.UserService;

@RestController
@RequestMapping(ApiPaths.AUTH)
public class AuthController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public AuthController(UserService userService, UserRepository userRepository, JwtService jwtService) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    /**
     * Public registration was intentionally removed.
     * Only ADMIN can create accounts through /api/v1/admin/users.
     */

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        User u = userRepository.findByEmail(req.email.toLowerCase().trim())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        if (!userService.checkPassword(u, req.password)) {
            throw new IllegalArgumentException("Invalid credentials or account not activated yet");
        }

        String token = jwtService.generate(u);
        return new AuthResponse("logged_in", u.getId(), u.getRole().name(), token);
    }

    @GetMapping("/invite/validate")
    public PasswordSetupValidationResponse validateInvite(@RequestParam String token) {
        return userService.validateInviteToken(token);
    }

    @PostMapping("/setup-password")
    public UserResponse setupPassword(@Valid @RequestBody PasswordSetupRequest request) {
        return userService.setupPassword(request);
    }
}
