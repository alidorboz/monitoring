package com.designet.monitoring.integrations;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.*;
@Entity
@Table(name = "integrations")
public class Integration {
    @Id
    @GeneratedValue(strategy=GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String projectId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IntegrationType type;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IntegrationStatus status;
    @Column(nullable = false)
    private String baseUrl;
    @Column(nullable = false)
    private String username;
    @Column(nullable = false)
    private String secretRef;

    @Column
    private Instant lastSyncAt;
    @Column(nullable = false, updatable = false)
    private Instant createdAt= Instant.now();
    public Integration() {} 
    public String getId() { return id; }
    public String getProjectId() { return projectId; }  
    public IntegrationType getType() { return type; }
    public IntegrationStatus getStatus() { return status; }
    public String getBaseUrl() { return baseUrl; }
    public String getUsername() { return username; }
    public String getSecretRef() { return secretRef; }
    public Instant getLastSyncAt() { return lastSyncAt; }
    public Instant getCreatedAt() { return createdAt; }

    public void setId(String id) { this.id = id; }
    public void setProjectId(String projectId) { this.projectId = projectId; }
    public void setType(IntegrationType type) { this.type = type; }
    public void setStatus(IntegrationStatus status) { this.status = status; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public void setUsername(String username) { this.username = username; }
    public void setSecretRef(String secretRef) { this.secretRef = secretRef; }
    public void setLastSyncAt(Instant lastSyncAt) { this.lastSyncAt = lastSyncAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    
}
