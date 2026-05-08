package com.designet.monitoring.users;

import java.time.Instant;

public class AdminCreateUserResponse {
    private UserResponse user;
    private String inviteToken;
    private String inviteLink;
    private Instant expiresAt;

    public AdminCreateUserResponse(User user, String inviteToken, String inviteLink, Instant expiresAt) {
        this.user = new UserResponse(user);
        this.inviteToken = inviteToken;
        this.inviteLink = inviteLink;
        this.expiresAt = expiresAt;
    }

    public UserResponse getUser() { return user; }
    public String getInviteToken() { return inviteToken; }
    public String getInviteLink() { return inviteLink; }
    public Instant getExpiresAt() { return expiresAt; }
}
