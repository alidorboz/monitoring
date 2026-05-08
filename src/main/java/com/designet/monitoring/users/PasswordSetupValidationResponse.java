package com.designet.monitoring.users;

import java.time.Instant;

public class PasswordSetupValidationResponse {
    private boolean valid;
    private String email;
    private String fullName;
    private Instant expiresAt;

    public PasswordSetupValidationResponse(boolean valid, User user) {
        this.valid = valid;
        if (user != null) {
            this.email = user.getEmail();
            this.fullName = user.getFullName();
            this.expiresAt = user.getPasswordSetupExpiresAt();
        }
    }

    public boolean isValid() { return valid; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public Instant getExpiresAt() { return expiresAt; }
}
