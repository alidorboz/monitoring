package com.designet.monitoring.deployments;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class DeploymentTargetCreateRequest {

    @NotBlank
    public String projectId;

    @NotBlank
    public String host;

    @NotNull
    @Min(1)
    public Integer port = 22;

    @NotBlank
    public String username;

    public String password;

    public String privateKeyPath;

    @NotBlank
    public String deployPath;

    public String appName;

    public String deployCommand;

    public Boolean active = true;
}