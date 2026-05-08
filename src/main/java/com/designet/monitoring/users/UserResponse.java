package com.designet.monitoring.users;

import java.time.Instant;

public class UserResponse {
    private String id;
    private String fullName;
    private String email;
    private Role role;
    private boolean enabled;
    private boolean passwordConfigured;
    private Instant invitedAt;
    private Instant createdAt;
    private Instant updatedAt;

    public UserResponse(User user) {
        this.id = user.getId();
        this.fullName = user.getFullName();
        this.email = user.getEmail();
        this.role = user.getRole();
        this.enabled = user.isEnabled();
        this.passwordConfigured = user.getPasswordSetAt() != null && user.getPasswordHash() != null;
        this.invitedAt = user.getInvitedAt();
        this.createdAt = user.getCreatedAt();
        this.updatedAt = user.getUpdatedAt();
    }

    public String getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public Role getRole() { return role; }
    public boolean isEnabled() { return enabled; }
    public boolean isPasswordConfigured() { return passwordConfigured; }
    public Instant getInvitedAt() { return invitedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
