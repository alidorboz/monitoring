package com.designet.monitoring.deployments;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "deployment_executions")
public class DeploymentExecution {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String pipelineExecutionId;

    @Column(nullable = false)
    private String deploymentTargetId;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private DeploymentStatus status;

    @Column(nullable = false)
    private Instant startedAt = Instant.now();

    @Column
    private Instant finishedAt;

    @Column(columnDefinition = "TEXT")
    private String output;

    @Column(columnDefinition = "TEXT")
    private String error;

    // Constructeur vide requis par JPA
    public DeploymentExecution() {
    }

    public DeploymentExecution(String pipelineExecutionId, String deploymentTargetId, DeploymentStatus status) {
        this.pipelineExecutionId = pipelineExecutionId;
        this.deploymentTargetId = deploymentTargetId;
        this.status = status;
    }

    // --- Getters ---
    public String getId() { return id; }
    public String getPipelineExecutionId() { return pipelineExecutionId; }
    public String getDeploymentTargetId() { return deploymentTargetId; }
    public DeploymentStatus getStatus() { return status; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getFinishedAt() { return finishedAt; }
    public String getOutput() { return output; }
    public String getError() { return error; }

    // --- Setters ---
    public void setPipelineExecutionId(String pipelineExecutionId) { this.pipelineExecutionId = pipelineExecutionId; }
    public void setDeploymentTargetId(String deploymentTargetId) { this.deploymentTargetId = deploymentTargetId; }
    public void setStatus(DeploymentStatus status) { this.status = status; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public void setFinishedAt(Instant finishedAt) { this.finishedAt = finishedAt; }
    public void setOutput(String output) { this.output = output; }
    public void setError(String error) { this.error = error; }
}
