package com.designet.monitoring.auth;

public class AuthResponse {
    public String message;
    public String userId;
    public String role;

    /** New frontend reads token. Kept accessToken for backward compatibility. */
    public String token;
    public String accessToken;
    public String tokenType = "Bearer";

    public AuthResponse(String message, String userId, String role, String accessToken) {
        this.message = message;
        this.userId = userId;
        this.role = role;
        this.token = accessToken;
        this.accessToken = accessToken;
    }
}
