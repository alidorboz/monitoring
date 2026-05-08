package com.designet.monitoring.users;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {
    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<UserResponse> listUsers() {
        return userService.listUsers();
    }

    @PostMapping
    public AdminCreateUserResponse createUser(@Valid @RequestBody AdminCreateUserRequest request) {
        return userService.createUserByAdmin(request);
    }

    @PutMapping("/{id}")
    public UserResponse updateUser(@PathVariable String id, @Valid @RequestBody AdminUpdateUserRequest request) {
        return userService.updateUser(id, request);
    }

    @PostMapping("/{id}/regenerate-invite")
    public AdminCreateUserResponse regenerateInvite(@PathVariable String id) {
        return userService.regenerateInvite(id);
    }
}
