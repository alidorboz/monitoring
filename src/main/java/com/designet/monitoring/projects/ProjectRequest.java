package com.designet.monitoring.projects;

import jakarta.validation.constraints.NotBlank;

public class ProjectRequest {
    @NotBlank(message = "name is required")
    private String name;

    private String description;
    private String clientName;
    private String projectType;

    @NotBlank(message = "repositoryUrl is required")
    private String repositoryUrl;

    private String defaultBranch;
    private ProjectEnvironment environment;
    private ProjectStatus status;
    private SourceProvider sourceProvider;

    private String webhookUrl;
    private String webhookSecret;
    private String accessToken;
    private String sshPublicKey;

    private String deploymentServerName;
    private String deploymentServerUrl;
    private CiTool ciTool;

    /** Optional server target created directly from the Add Project modal. */
    private String deployHost;
    private Integer deployPort = 22;
    private String deployUsername;
    private String deployPassword;
    private String deployPrivateKeyPath;
    private String deployPath;
    private String deployCommand;
    private String appName;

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

    public SourceProvider getSourceProvider() { return sourceProvider; }
    public void setSourceProvider(SourceProvider sourceProvider) { this.sourceProvider = sourceProvider; }

    public String getWebhookUrl() { return webhookUrl; }
    public void setWebhookUrl(String webhookUrl) { this.webhookUrl = webhookUrl; }

    public String getWebhookSecret() { return webhookSecret; }
    public void setWebhookSecret(String webhookSecret) { this.webhookSecret = webhookSecret; }

    public String getAccessToken() { return accessToken; }
    public void setAccessToken(String accessToken) { this.accessToken = accessToken; }

    public String getSshPublicKey() { return sshPublicKey; }
    public void setSshPublicKey(String sshPublicKey) { this.sshPublicKey = sshPublicKey; }

    public String getDeploymentServerName() { return deploymentServerName; }
    public void setDeploymentServerName(String deploymentServerName) { this.deploymentServerName = deploymentServerName; }

    public String getDeploymentServerUrl() { return deploymentServerUrl; }
    public void setDeploymentServerUrl(String deploymentServerUrl) { this.deploymentServerUrl = deploymentServerUrl; }

    public CiTool getCiTool() { return ciTool; }
    public void setCiTool(CiTool ciTool) { this.ciTool = ciTool; }

    public String getDeployHost() { return deployHost; }
    public void setDeployHost(String deployHost) { this.deployHost = deployHost; }

    public Integer getDeployPort() { return deployPort; }
    public void setDeployPort(Integer deployPort) { this.deployPort = deployPort; }

    public String getDeployUsername() { return deployUsername; }
    public void setDeployUsername(String deployUsername) { this.deployUsername = deployUsername; }

    public String getDeployPassword() { return deployPassword; }
    public void setDeployPassword(String deployPassword) { this.deployPassword = deployPassword; }

    public String getDeployPrivateKeyPath() { return deployPrivateKeyPath; }
    public void setDeployPrivateKeyPath(String deployPrivateKeyPath) { this.deployPrivateKeyPath = deployPrivateKeyPath; }

    public String getDeployPath() { return deployPath; }
    public void setDeployPath(String deployPath) { this.deployPath = deployPath; }

    public String getDeployCommand() { return deployCommand; }
    public void setDeployCommand(String deployCommand) { this.deployCommand = deployCommand; }

    public String getAppName() { return appName; }
    public void setAppName(String appName) { this.appName = appName; }
}
