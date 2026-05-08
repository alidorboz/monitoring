package com.designet.monitoring.projects;

import java.time.Instant;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import com.designet.monitoring.deployments.DeploymentServer;

@Entity
@Table(name = "projects")
public class Project {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String clientName;

    private String projectType;

    @Column(nullable = false)
    private String repositoryUrl;

    private String defaultBranch;

    @Enumerated(EnumType.STRING)
    private ProjectEnvironment environment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProjectStatus status = ProjectStatus.ACTIVE;

    private String webhookUrl;

    @Column(length = 128)
    private String webhookSecret;

    private String accessToken;

    @Enumerated(EnumType.STRING)
    private SourceProvider sourceProvider = SourceProvider.GITHUB;

    @Column(columnDefinition = "TEXT")
    private String sshPublicKey;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "deployment_server_id")
    private DeploymentServer deploymentServer;

    @Enumerated(EnumType.STRING)
    private CiTool ciTool;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

     @Column(nullable = false)
    private boolean active = true;

    public Project() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }

    public String getProjectType() { return projectType; }
    public void setProjectType(String projectType) { this.projectType = projectType; }

    public String getRepositoryUrl() { return repositoryUrl; }
    public void setRepositoryUrl(String repositoryUrl) { this.repositoryUrl = repositoryUrl; }

    public String getDefaultBranch() { return defaultBranch; }
    public void setDefaultBranch(String defaultBranch) { this.defaultBranch = defaultBranch; }

    public ProjectEnvironment getEnvironment() { return environment; }
    public void setEnvironment(ProjectEnvironment environment) { this.environment = environment; }

    public ProjectStatus getStatus() { return status; }
    public void setStatus(ProjectStatus status) { this.status = status; }

    public String getWebhookUrl() { return webhookUrl; }
    public void setWebhookUrl(String webhookUrl) { this.webhookUrl = webhookUrl; }

    public String getWebhookSecret() { return webhookSecret; }
    public void setWebhookSecret(String webhookSecret) { this.webhookSecret = webhookSecret; }

    public String getAccessToken() { return accessToken; }
    public void setAccessToken(String accessToken) { this.accessToken = accessToken; }

    public SourceProvider getSourceProvider() { return sourceProvider; }
    public void setSourceProvider(SourceProvider sourceProvider) { this.sourceProvider = sourceProvider; }

    public String getSshPublicKey() { return sshPublicKey; }
    public void setSshPublicKey(String sshPublicKey) { this.sshPublicKey = sshPublicKey; }

    public DeploymentServer getDeploymentServer() { return deploymentServer; }
    public void setDeploymentServer(DeploymentServer deploymentServer) { this.deploymentServer = deploymentServer; }

    public CiTool getCiTool() { return ciTool; }
    public void setCiTool(CiTool ciTool) { this.ciTool = ciTool; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
