package com.designet.monitoring.deployments;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/deploy")
public class DeploymentController {

    private final DeploymentService deploymentService;

    public DeploymentController(DeploymentService deploymentService) {
        this.deploymentService = deploymentService;
    }

    @PostMapping("/status")
    public ResponseEntity<String> receiveDeploymentStatus(@Valid @RequestBody DeploymentStatusRequest payload) {
        
        deploymentService.processDeploymentStatus(payload);
        return ResponseEntity.ok("Deployment status logged successfully");
    }
    
    @PostMapping("/execute")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> executeDeployment(@Valid @RequestBody DeploymentCreateRequest request) {
        try {
            DeploymentExecutionResponse response = deploymentService.executeDeployment(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            // 404 = ressource non trouvée (le target demandé n'existe pas en BDD)
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/executions/{projectId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DEV')")
    public ResponseEntity<List<DeploymentExecutionResponse>> getDeploymentExecutions(@PathVariable String projectId) {
        List<DeploymentExecutionResponse> executions = deploymentService.getExecutions(projectId);
        return ResponseEntity.ok(executions);
    }

    @GetMapping("/targets/{projectId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DEV')")
    public ResponseEntity<List<DeploymentTargetResponse>> getDeploymentTargets(@PathVariable String projectId) {
        List<DeploymentTargetResponse> targets = deploymentService.getTargets(projectId);
        return ResponseEntity.ok(targets);
    }

   @PostMapping("/targets")
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<DeploymentTargetResponse> createDeploymentTarget(
        @Valid @RequestBody DeploymentTargetCreateRequest request) {

    DeploymentTargetResponse response = deploymentService.createTarget(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
}}
