package com.designet.monitoring.projects;

import java.time.Instant;

public class ProjectResponse {
    private String id;
    private String name;
    private String description;
    private String clientName;
    private String projectType;
    private String repositoryUrl;
    private String defaultBranch;
    private ProjectEnvironment environment;
    private ProjectStatus status;
    private SourceProvider sourceProvider;
    private String webhookUrl;
    private boolean accessTokenConfigured;
    private boolean webhookSecretConfigured;
    private String deploymentServerName;
    private String deploymentServerUrl;
    private String deployHost;
    private Integer deployPort;
    private String deployUsername;
    private String deployPath;
    private String deployCommand;
    private String deployPrivateKeyPath;
    private String appName;
    private boolean deployTargetConfigured;
    private CiTool ciTool;
    private Instant createdAt;
    private Instant updatedAt;

    public ProjectResponse(Project project) {
        this.id = project.getId();
        this.name = project.getName();
        this.description = project.getDescription();
        this.clientName = project.getClientName();
        this.projectType = project.getProjectType();
        this.repositoryUrl = project.getRepositoryUrl();
        this.defaultBranch = project.getDefaultBranch();
        this.environment = project.getEnvironment();
        this.status = project.getStatus();
        this.sourceProvider = project.getSourceProvider();
        this.webhookUrl = project.getWebhookUrl();
        this.accessTokenConfigured = project.getAccessToken() != null && !project.getAccessToken().isBlank();
        this.webhookSecretConfigured = project.getWebhookSecret() != null && !project.getWebhookSecret().isBlank();
        if (project.getDeploymentServer() != null) {
            this.deploymentServerName = project.getDeploymentServer().getName();
            this.deploymentServerUrl = project.getDeploymentServer().getUrl();
        }
        this.ciTool = project.getCiTool();
        this.createdAt = project.getCreatedAt();
        this.updatedAt = project.getUpdatedAt();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getClientName() { return clientName; }
    public String getProjectType() { return projectType; }
    public String getRepositoryUrl() { return repositoryUrl; }
    public String getDefaultBranch() { return defaultBranch; }
    public ProjectEnvironment getEnvironment() { return environment; }
    public ProjectStatus getStatus() { return status; }
    public SourceProvider getSourceProvider() { return sourceProvider; }
    public String getWebhookUrl() { return webhookUrl; }
    public boolean isAccessTokenConfigured() { return accessTokenConfigured; }
    public boolean isWebhookSecretConfigured() { return webhookSecretConfigured; }
    public String getDeploymentServerName() { return deploymentServerName; }
    public String getDeploymentServerUrl() { return deploymentServerUrl; }
    public String getDeployHost() { return deployHost; }
    public Integer getDeployPort() { return deployPort; }
    public String getDeployUsername() { return deployUsername; }
    public String getDeployPath() { return deployPath; }
    public String getDeployCommand() { return deployCommand; }
    public String getDeployPrivateKeyPath() { return deployPrivateKeyPath; }
    public String getAppName() { return appName; }
    public boolean isDeployTargetConfigured() { return deployTargetConfigured; }
    public CiTool getCiTool() { return ciTool; }

    public void setDeployHost(String deployHost) { this.deployHost = deployHost; }
    public void setDeployPort(Integer deployPort) { this.deployPort = deployPort; }
    public void setDeployUsername(String deployUsername) { this.deployUsername = deployUsername; }
    public void setDeployPath(String deployPath) { this.deployPath = deployPath; }
    public void setDeployCommand(String deployCommand) { this.deployCommand = deployCommand; }
    public void setDeployPrivateKeyPath(String deployPrivateKeyPath) { this.deployPrivateKeyPath = deployPrivateKeyPath; }
    public void setAppName(String appName) { this.appName = appName; }
    public void setDeployTargetConfigured(boolean deployTargetConfigured) { this.deployTargetConfigured = deployTargetConfigured; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
