package com.designet.monitoring.deployments;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.*;

@Entity
@Table(name = "deployment_targets")
public class DeploymentTarget {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String projectId;

    @Column(nullable = false)
    private String host;

    @Column(nullable = false)
    private Integer port = 22;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column
    private String privateKeyPath;

    @Column(nullable = false)
    private String deployPath;

    @Column
    private String appName;

    @Column(columnDefinition = "TEXT")
    private String deployCommand;

    @Column(nullable = false)
    private boolean active = true;

    public DeploymentTarget() {
    }

    public DeploymentTarget(String projectId, String host, Integer port,
                            String username, String password,
                            String privateKeyPath, String deployPath, String appName) {
        this.projectId = projectId;
        this.host = host;
        this.port = (port != null) ? port : 22;
        this.username = username;
        this.password = password;
        this.privateKeyPath = privateKeyPath;
        this.deployPath = deployPath;
        this.appName = appName;
        this.active = true;
    }

    // --- Getters ---
    public String getId() { return id; }
    public String getProjectId() { return projectId; }
    public String getHost() { return host; }
    public Integer getPort() { return port; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getPrivateKeyPath() { return privateKeyPath; }
    public String getDeployPath() { return deployPath; }
    public String getAppName() { return appName; }
    public String getDeployCommand() { return deployCommand; }
    public boolean isActive() { return active; }

    // --- Setters ---
    public void setProjectId(String projectId) { this.projectId = projectId; }
    public void setHost(String host) { this.host = host; }
    public void setPort(Integer port) { this.port = port; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setPrivateKeyPath(String privateKeyPath) { this.privateKeyPath = privateKeyPath; }
    public void setDeployPath(String deployPath) { this.deployPath = deployPath; }
    public void setAppName(String appName) { this.appName = appName; }
    public void setDeployCommand(String deployCommand) { this.deployCommand = deployCommand; }
    public void setActive(boolean active) { this.active = active; }
}
