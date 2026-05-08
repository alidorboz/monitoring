package com.designet.monitoring.users;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false, unique = true)
    private String email;

    /**
     * Never store plain passwords. Invited users get a random unusable hash until
     * they open the setup link and create their own password.
     */
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false)
    private boolean enabled = true;

    /**
     * The real invite token is returned once to the admin/front-end. Only its hash
     * is stored in database so the admin cannot recover it later.
     */
    @Column(length = 128)
    private String passwordSetupTokenHash;

    private Instant passwordSetupExpiresAt;
    private Instant invitedAt;
    private Instant passwordSetAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    private Instant updatedAt = Instant.now();

    @PreUpdate
    public void touch() {
        this.updatedAt = Instant.now();
    }

    public User() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public String getPasswordSetupTokenHash() { return passwordSetupTokenHash; }
    public void setPasswordSetupTokenHash(String passwordSetupTokenHash) { this.passwordSetupTokenHash = passwordSetupTokenHash; }

    public Instant getPasswordSetupExpiresAt() { return passwordSetupExpiresAt; }
    public void setPasswordSetupExpiresAt(Instant passwordSetupExpiresAt) { this.passwordSetupExpiresAt = passwordSetupExpiresAt; }

    public Instant getInvitedAt() { return invitedAt; }
    public void setInvitedAt(Instant invitedAt) { this.invitedAt = invitedAt; }

    public Instant getPasswordSetAt() { return passwordSetAt; }
    public void setPasswordSetAt(Instant passwordSetAt) { this.passwordSetAt = passwordSetAt; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
