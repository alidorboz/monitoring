package com.designet.monitoring.integrations;

import java.util.List;

import org.springframework.stereotype.Service;

import com.designet.monitoring.integrations.github.GithubClient;
import com.designet.monitoring.integrations.jenkins.JenkinsClient;
import com.designet.monitoring.pipelines.PipelineSyncService;
import com.designet.monitoring.projects.ProjectResponse;
import com.designet.monitoring.projects.ProjectService;

@Service
public class IntegrationService {

    private final IntegrationRepository integrationRepository;
    private final ProjectService projectService;
    private final GithubClient githubClient;
    private final JenkinsClient jenkinsClient;
    private final PipelineSyncService pipelineSyncService;

    public IntegrationService(
            IntegrationRepository integrationRepository,
            ProjectService projectService,
            GithubClient githubClient,
            JenkinsClient jenkinsClient,
            PipelineSyncService pipelineSyncService
    ) {
        this.integrationRepository = integrationRepository;
        this.projectService = projectService;
        this.githubClient = githubClient;
        this.jenkinsClient = jenkinsClient;
        this.pipelineSyncService = pipelineSyncService;
    }

    public Integration create(String projectId, IntegrationCreateRequest req) {
        ProjectResponse project = projectService.getById(projectId);

        Integration integration = new Integration();
        integration.setProjectId(project.getId());
        integration.setType(req.type);
        integration.setBaseUrl(req.baseUrl != null ? req.baseUrl.trim() : null);
        integration.setUsername(req.username != null ? req.username.trim() : null);
        integration.setSecretRef(req.secretRef != null ? req.secretRef.trim() : null);
        integration.setStatus(IntegrationStatus.DISABLED);

        return integrationRepository.save(integration);
    }

    public List<Integration> listByProject(String projectId) {
        projectService.getById(projectId);
        return integrationRepository.findByProjectId(projectId);
    }

    public Integration getById(String integrationId) {
        return integrationRepository.findById(integrationId)
                .orElseThrow(() -> new RuntimeException("Integration not found"));
    }

    public IntegrationTestResponse testConnection(String integrationId) {
        Integration integration = getById(integrationId);

        boolean success = switch (integration.getType()) {
            case GITHUB -> githubClient.testConnection(
                    integration.getBaseUrl(),
                    integration.getSecretRef()
            );
            case JENKINS -> jenkinsClient.testConnection(
                    integration.getBaseUrl(),
                    integration.getUsername(),
                    integration.getSecretRef()
            );
        };

        integration.setStatus(success ? IntegrationStatus.OK : IntegrationStatus.FAIL);
        integrationRepository.save(integration);

        return new IntegrationTestResponse(
                success,
                success ? "Connection successful" : "Connection failed",
                integration.getStatus().name()
        );
    }

    public IntegrationTestResponse sync(String integrationId) {
        Integration integration = getById(integrationId);

        if (integration.getStatus() != IntegrationStatus.OK) {
            return new IntegrationTestResponse(
                    false,
                    "Integration is not connected",
                    integration.getStatus().name()
            );
        }

        pipelineSyncService.syncIntegration(integrationId);

        return new IntegrationTestResponse(
                true,
                "Sync executed successfully",
                integration.getStatus().name()
        );
    }
}