package com.designet.monitoring.deployments;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface DeploymentTargetRepository extends JpaRepository<DeploymentTarget, String> {

    List<DeploymentTarget> findByProjectId(String projectId);

    List<DeploymentTarget> findByProjectIdAndActiveTrue(String projectId);
}
