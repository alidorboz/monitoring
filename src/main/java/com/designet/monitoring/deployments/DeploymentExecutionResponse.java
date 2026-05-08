package com.designet.monitoring.deployments;

import java.time.Instant;

public class DeploymentExecutionResponse {

    private String id;
    private String pipelineExecutionId;
    private String deploymentTargetId;
    private DeploymentStatus status;
    private Instant startedAt;
    private Instant finishedAt;
    private String output;
    private String error;

    public DeploymentExecutionResponse() {}

    public DeploymentExecutionResponse(DeploymentExecution execution) {
        this.id = execution.getId();
        this.pipelineExecutionId = execution.getPipelineExecutionId();
        this.deploymentTargetId = execution.getDeploymentTargetId();
        this.status = execution.getStatus();
        this.startedAt = execution.getStartedAt();
        this.finishedAt = execution.getFinishedAt();
        this.output = execution.getOutput();
        this.error = execution.getError();
    }

    public String getId() { return id; }
    public String getPipelineExecutionId() { return pipelineExecutionId; }
    public String getDeploymentTargetId() { return deploymentTargetId; }
    public DeploymentStatus getStatus() { return status; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getFinishedAt() { return finishedAt; }
    public String getOutput() { return output; }
    public String getError() { return error; }

    public void setId(String id) { this.id = id; }
    public void setPipelineExecutionId(String pipelineExecutionId) { this.pipelineExecutionId = pipelineExecutionId; }
    public void setDeploymentTargetId(String deploymentTargetId) { this.deploymentTargetId = deploymentTargetId; }
    public void setStatus(DeploymentStatus status) { this.status = status; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public void setFinishedAt(Instant finishedAt) { this.finishedAt = finishedAt; }
    public void setOutput(String output) { this.output = output; }
    public void setError(String error) { this.error = error; }
}
