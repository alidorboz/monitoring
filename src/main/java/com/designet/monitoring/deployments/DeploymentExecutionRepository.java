package com.designet.monitoring.deployments;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeploymentExecutionRepository extends JpaRepository<DeploymentExecution, String> {

    List<DeploymentExecution> findByDeploymentTargetIdOrderByStartedAtDesc(String deploymentTargetId);

    List<DeploymentExecution> findByPipelineExecutionIdOrderByStartedAtDesc(String pipelineExecutionId);
}