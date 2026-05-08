package com.designet.monitoring.users;

import jakarta.validation.constraints.Email;

public class AdminUpdateUserRequest {
    private String fullName;

    @Email(message = "email must be valid")
    private String email;

    private Role role;
    private Boolean enabled;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
}
