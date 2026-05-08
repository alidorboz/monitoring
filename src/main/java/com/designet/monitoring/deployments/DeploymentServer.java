package com.designet.monitoring.deployments;

import jakarta.persistence.*;

@Entity
@Table(name = "deployment_servers")
public class DeploymentServer {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String url;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeploymentServerStatus status = DeploymentServerStatus.ACTIVE;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public DeploymentServerStatus getStatus() { return status; }
    public void setStatus(DeploymentServerStatus status) { this.status = status; }
}
