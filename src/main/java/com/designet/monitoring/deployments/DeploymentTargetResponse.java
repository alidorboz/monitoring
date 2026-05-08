package com.designet.monitoring.deployments;

public class DeploymentTargetResponse {

    private String id;
    private String projectId;
    private String host;
    private Integer port;
    private String username;
    private String deployPath;
    private String appName;
    private String deployCommand;
    private boolean active;

    public DeploymentTargetResponse() {}

    public DeploymentTargetResponse(DeploymentTarget target) {
        this.id = target.getId();
        this.projectId = target.getProjectId();
        this.host = target.getHost();
        this.port = target.getPort();
        this.username = target.getUsername();
        this.deployPath = target.getDeployPath();
        this.appName = target.getAppName();
        this.deployCommand = target.getDeployCommand();
        this.active = target.isActive();
    }

    public String getId() { return id; }
    public String getProjectId() { return projectId; }
    public String getHost() { return host; }
    public Integer getPort() { return port; }
    public String getUsername() { return username; }
    public String getDeployPath() { return deployPath; }
    public String getAppName() { return appName; }
    public String getDeployCommand() { return deployCommand; }
    public boolean isActive() { return active; }

    public void setId(String id) { this.id = id; }
    public void setProjectId(String projectId) { this.projectId = projectId; }
    public void setHost(String host) { this.host = host; }
    public void setPort(Integer port) { this.port = port; }
    public void setUsername(String username) { this.username = username; }
    public void setDeployPath(String deployPath) { this.deployPath = deployPath; }
    public void setAppName(String appName) { this.appName = appName; }
    public void setDeployCommand(String deployCommand) { this.deployCommand = deployCommand; }
    public void setActive(boolean active) { this.active = active; }
}
