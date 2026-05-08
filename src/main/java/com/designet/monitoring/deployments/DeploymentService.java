package com.designet.monitoring.deployments;


import com.designet.monitoring.pipelines.PipelineExecution;
import com.designet.monitoring.pipelines.PipelineExecutionRepository;
import com.designet.monitoring.projects.ProjectService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DeploymentService {

    private final DeploymentTargetRepository deploymentTargetRepository;
    private final DeploymentExecutionRepository deploymentExecutionRepository;
    private final PipelineExecutionRepository pipelineExecutionRepository;
    private final ProjectService projectService;
    private final SshService sshService;

    public DeploymentService(
            DeploymentTargetRepository deploymentTargetRepository,
            DeploymentExecutionRepository deploymentExecutionRepository,
            PipelineExecutionRepository pipelineExecutionRepository,
            ProjectService projectService,
            SshService sshService
    ) {
        this.deploymentTargetRepository = deploymentTargetRepository;
        this.deploymentExecutionRepository = deploymentExecutionRepository;
        this.pipelineExecutionRepository = pipelineExecutionRepository;
        this.projectService = projectService;
        this.sshService = sshService;
    }

    public DeploymentTargetResponse createTarget(DeploymentTargetCreateRequest req) {
        projectService.getById(req.projectId);

        DeploymentTarget target = new DeploymentTarget();
        target.setProjectId(req.projectId);
        target.setHost(req.host.trim());
        target.setPort(req.port != null ? req.port : 22);
        target.setUsername(req.username.trim());
        target.setPassword(req.password);
        target.setPrivateKeyPath(req.privateKeyPath);
        target.setDeployPath(req.deployPath.trim());
        target.setAppName(req.appName);
        target.setDeployCommand(req.deployCommand);
        target.setActive(req.active != null ? req.active : true);

        DeploymentTarget saved = deploymentTargetRepository.save(target);
        return new DeploymentTargetResponse(saved);
    }

    public List<DeploymentTargetResponse> getTargets(String projectId) {
        projectService.getById(projectId);
        return deploymentTargetRepository.findByProjectId(projectId).stream()
                .map(DeploymentTargetResponse::new)
                .collect(Collectors.toList());
    }

    public DeploymentExecutionResponse executeDeployment(DeploymentCreateRequest req) {
        PipelineExecution pipelineExecution = pipelineExecutionRepository.findById(req.pipelineExecutionId)
                .orElseThrow(() -> new RuntimeException("Pipeline execution not found"));

        DeploymentTarget target = deploymentTargetRepository.findById(req.deploymentTargetId)
                .orElseThrow(() -> new RuntimeException("Deployment target not found"));

        if (!target.isActive()) {
            throw new RuntimeException("Deployment target is inactive");
        }

        DeploymentExecution deployment = new DeploymentExecution();
        deployment.setPipelineExecutionId(pipelineExecution.getId());
        deployment.setDeploymentTargetId(target.getId());
        deployment.setStatus(DeploymentStatus.RUNNING);
        deployment.setStartedAt(Instant.now());

        deployment = deploymentExecutionRepository.save(deployment);

        try {
            String output = sshService.executeCommand(
                    target.getHost(),
                    target.getPort(),
                    target.getUsername(),
                    target.getPassword(),
                    target.getPrivateKeyPath(),
                    req.command
            );

            deployment.setStatus(DeploymentStatus.SUCCESS);
            deployment.setOutput(output);
            deployment.setFinishedAt(Instant.now());

        } catch (Exception e) {
            deployment.setStatus(DeploymentStatus.FAILED);
            deployment.setError(e.getMessage());
            deployment.setFinishedAt(Instant.now());
        }

        DeploymentExecution saved = deploymentExecutionRepository.save(deployment);
        return new DeploymentExecutionResponse(saved);
    }

    public List<DeploymentExecutionResponse> getExecutions(String projectId) {
        
        List<DeploymentTarget> targets = deploymentTargetRepository.findByProjectId(projectId);
        return targets.stream()
                .flatMap(t -> deploymentExecutionRepository.findByDeploymentTargetIdOrderByStartedAtDesc(t.getId()).stream())
                .map(DeploymentExecutionResponse::new)
                .collect(Collectors.toList());
    }

    public void processDeploymentStatus(DeploymentStatusRequest payload) {
    
    }

    public List<DeploymentExecution> listExecutionsByTarget(String deploymentTargetId) {
        return deploymentExecutionRepository.findByDeploymentTargetIdOrderByStartedAtDesc(deploymentTargetId);
    }

    public List<DeploymentExecution> listExecutionsByPipelineExecution(String pipelineExecutionId) {
        return deploymentExecutionRepository.findByPipelineExecutionIdOrderByStartedAtDesc(pipelineExecutionId);
    }
}