package com.designet.monitoring.deployments;

import jakarta.validation.constraints.NotBlank;

public class DeploymentCreateRequest {

    @NotBlank
    public String pipelineExecutionId;

    @NotBlank
    public String deploymentTargetId;

    @NotBlank
    public String command;
}