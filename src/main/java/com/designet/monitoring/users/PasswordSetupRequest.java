package com.designet.monitoring.users;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PasswordSetupRequest {
    @NotBlank(message = "token is required")
    private String token;

    @Size(min = 8, message = "password must contain at least 8 characters")
    @NotBlank(message = "password is required")
    private String password;

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
