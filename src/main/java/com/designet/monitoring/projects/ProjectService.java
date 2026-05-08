package com.designet.monitoring.projects;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.designet.monitoring.audit.AuditService;
import com.designet.monitoring.deployments.DeploymentServer;
import com.designet.monitoring.deployments.DeploymentServerStatus;
import com.designet.monitoring.deployments.DeploymentTarget;
import com.designet.monitoring.deployments.DeploymentTargetRepository;
import com.designet.monitoring.logs.LogLevel;
import com.designet.monitoring.logs.LogLine;
import com.designet.monitoring.logs.LogService;
import com.designet.monitoring.logs.LogSource;
import com.designet.monitoring.logs.LogStatus;
import com.designet.monitoring.logs.LogType;
import com.designet.monitoring.pipelines.Pipeline;
import com.designet.monitoring.pipelines.PipelineRepository;
import com.designet.monitoring.pipelines.PipelineSource;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final DeploymentTargetRepository deploymentTargetRepository;
    private final PipelineRepository pipelineRepository;
    private final LogService logService;
    private final AuditService auditService;

    public ProjectService(ProjectRepository projectRepository,
                          DeploymentTargetRepository deploymentTargetRepository,
                          PipelineRepository pipelineRepository,
                          LogService logService,
                          AuditService auditService) {
        this.projectRepository = projectRepository;
        this.deploymentTargetRepository = deploymentTargetRepository;
        this.pipelineRepository = pipelineRepository;
        this.logService = logService;
        this.auditService = auditService;
    }

    private String getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserDetails) {
            return ((UserDetails) auth.getPrincipal()).getUsername();
        }
        return "SYSTEM";
    }

    @Transactional
    public ProjectResponse create(ProjectRequest req) {
        normalizeProjectRequest(req);
        Project p = new Project();
        mapToEntity(req, p);
        if (p.getStatus() == null) {
            p.setStatus(ProjectStatus.ACTIVE);
        }
        if (p.getCiTool() == null) {
            p.setCiTool(CiTool.GITHUB_ACTIONS);
        }
        if (p.getSourceProvider() == null) {
            p.setSourceProvider(SourceProvider.GITHUB);
        }

        Project saved = projectRepository.save(p);
        upsertDeploymentTargetFromProjectForm(saved.getId(), req);
        upsertPipelineFromProjectForm(saved, req);
        createProjectSetupLogs(saved, req);
        auditService.logAction(getCurrentUser(), "CREATED", "Project");
        return responseFrom(saved);
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getAll() {
        return projectRepository.findAll().stream()
                .map(this::responseFrom)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProjectResponse getById(String id) {
        Project p = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        return responseFrom(p);
    }

    @Transactional
    public ProjectResponse update(String id, ProjectRequest req) {
        normalizeProjectRequest(req);
        Project p = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        mapToEntity(req, p);
        Project updated = projectRepository.save(p);
        upsertDeploymentTargetFromProjectForm(updated.getId(), req);
        upsertPipelineFromProjectForm(updated, req);
        createSimpleLog(updated, LogType.APPLICATION, LogStatus.SUCCESS, "Configuration projet mise à jour", "project-update");
        auditService.logAction(getCurrentUser(), "UPDATED", "Project");
        return responseFrom(updated);
    }

    @Transactional
    public void delete(String id) {
        deploymentTargetRepository.findByProjectId(id).forEach(deploymentTargetRepository::delete);
        pipelineRepository.findByProjectId(id).forEach(pipelineRepository::delete);
        projectRepository.deleteById(id);
        auditService.logAction(getCurrentUser(), "DELETED", "Project");
    }

    private ProjectResponse responseFrom(Project project) {
        ProjectResponse response = new ProjectResponse(project);
        deploymentTargetRepository.findByProjectId(project.getId()).stream().findFirst().ifPresent(target -> {
            response.setDeployTargetConfigured(true);
            response.setDeployHost(target.getHost());
            response.setDeployPort(target.getPort());
            response.setDeployUsername(target.getUsername());
            response.setDeployPath(target.getDeployPath());
            response.setDeployCommand(target.getDeployCommand());
            response.setDeployPrivateKeyPath(target.getPrivateKeyPath());
            response.setAppName(target.getAppName());
        });
        return response;
    }

    private void normalizeProjectRequest(ProjectRequest req) {
        if (req.getDefaultBranch() == null || req.getDefaultBranch().isBlank()) {
            req.setDefaultBranch("main");
        }
        if (req.getStatus() == null) {
            req.setStatus(ProjectStatus.ACTIVE);
        }
        if (req.getEnvironment() == null) {
            req.setEnvironment(ProjectEnvironment.DEV);
        }
        if (req.getSourceProvider() == null) {
            req.setSourceProvider(detectSourceProvider(req.getRepositoryUrl()));
        }
        if (req.getCiTool() == null || req.getCiTool() == CiTool.GITHUB) {
            req.setCiTool(defaultCiTool(req.getSourceProvider()));
        }
        if (req.getWebhookUrl() == null || req.getWebhookUrl().isBlank()) {
            req.setWebhookUrl(defaultWebhookUrl(req.getSourceProvider(), req.getCiTool()));
        }
        if (req.getWebhookSecret() == null || req.getWebhookSecret().isBlank()) {
            req.setWebhookSecret("whsec_" + UUID.randomUUID().toString().replace("-", ""));
        }
        if ((req.getDeploymentServerUrl() == null || req.getDeploymentServerUrl().isBlank())
                && req.getDeployHost() != null && !req.getDeployHost().isBlank()
                && req.getDeployUsername() != null && !req.getDeployUsername().isBlank()) {
            int port = req.getDeployPort() != null ? req.getDeployPort() : 22;
            req.setDeploymentServerUrl("ssh://" + req.getDeployUsername().trim() + "@" + req.getDeployHost().trim() + ":" + port);
        }
        if (req.getDeploymentServerName() == null || req.getDeploymentServerName().isBlank()) {
            req.setDeploymentServerName("Serveur de déploiement");
        }
        if (req.getAppName() == null || req.getAppName().isBlank()) {
            req.setAppName(slug(req.getName()));
        }
    }

    private void mapToEntity(ProjectRequest req, Project p) {
        if (req.getName() != null && !req.getName().isBlank()) p.setName(req.getName().trim());
        if (req.getDescription() != null) p.setDescription(req.getDescription().trim());
        if (req.getClientName() != null) p.setClientName(req.getClientName().trim());
        if (req.getProjectType() != null) p.setProjectType(req.getProjectType().trim());
        if (req.getRepositoryUrl() != null && !req.getRepositoryUrl().isBlank()) p.setRepositoryUrl(req.getRepositoryUrl().trim());
        if (req.getDefaultBranch() != null) p.setDefaultBranch(req.getDefaultBranch().trim());
        if (req.getEnvironment() != null) p.setEnvironment(req.getEnvironment());
        if (req.getStatus() != null) {
            p.setStatus(req.getStatus());
            p.setActive(req.getStatus() == ProjectStatus.ACTIVE);
        }
        if (req.getSourceProvider() != null) p.setSourceProvider(req.getSourceProvider());
        if (req.getWebhookUrl() != null) p.setWebhookUrl(req.getWebhookUrl().trim());
        if (req.getWebhookSecret() != null) p.setWebhookSecret(req.getWebhookSecret().trim());
        if (req.getAccessToken() != null) p.setAccessToken(req.getAccessToken());
        if (req.getSshPublicKey() != null) p.setSshPublicKey(req.getSshPublicKey());
        if (req.getCiTool() != null) p.setCiTool(req.getCiTool());

        if (req.getDeploymentServerUrl() != null && !req.getDeploymentServerUrl().isBlank()) {
            if (p.getDeploymentServer() == null) {
                DeploymentServer ds = new DeploymentServer();
                ds.setStatus(DeploymentServerStatus.ACTIVE);
                p.setDeploymentServer(ds);
            }
            p.getDeploymentServer().setUrl(req.getDeploymentServerUrl().trim());
            p.getDeploymentServer().setName(req.getDeploymentServerName() != null && !req.getDeploymentServerName().isBlank()
                    ? req.getDeploymentServerName().trim()
                    : "Serveur de déploiement");
        }
    }

    private void upsertDeploymentTargetFromProjectForm(String projectId, ProjectRequest req) {
        if (req.getDeployHost() == null || req.getDeployHost().isBlank()) return;
        if (req.getDeployUsername() == null || req.getDeployUsername().isBlank()) return;
        if (req.getDeployPath() == null || req.getDeployPath().isBlank()) return;

        DeploymentTarget target = deploymentTargetRepository.findByProjectId(projectId)
                .stream()
                .findFirst()
                .orElseGet(DeploymentTarget::new);

        target.setProjectId(projectId);
        target.setHost(req.getDeployHost().trim());
        target.setPort(req.getDeployPort() != null ? req.getDeployPort() : 22);
        target.setUsername(req.getDeployUsername().trim());
        target.setPassword(req.getDeployPassword() != null ? req.getDeployPassword() : "");
        if (req.getDeployPrivateKeyPath() != null) target.setPrivateKeyPath(req.getDeployPrivateKeyPath().trim());
        target.setDeployPath(req.getDeployPath().trim());
        target.setDeployCommand(req.getDeployCommand());
        target.setAppName(req.getAppName());
        target.setActive(true);
        deploymentTargetRepository.save(target);
    }

    private void upsertPipelineFromProjectForm(Project project, ProjectRequest req) {
        PipelineSource source = mapPipelineSource(req.getCiTool());
        String externalId = slug(project.getName()) + "-" + source.name().toLowerCase();

        Pipeline pipeline = pipelineRepository.findByProjectIdAndExternalIdAndSource(project.getId(), externalId, source)
                .orElseGet(Pipeline::new);
        pipeline.setProjectId(project.getId());
        pipeline.setExternalId(externalId);
        pipeline.setSource(source);
        pipeline.setName(project.getName() + " / " + source.name());
        pipeline.setEnabled(project.isActive());
        pipelineRepository.save(pipeline);
    }

    private void createProjectSetupLogs(Project project, ProjectRequest req) {
        List<LogLine> setupLines = new ArrayList<>();
        setupLines.add(line("Projet créé par " + getCurrentUser(), LogLevel.INFO));
        setupLines.add(line("Repository: " + project.getRepositoryUrl(), LogLevel.INFO));
        setupLines.add(line("Branch: " + project.getDefaultBranch(), LogLevel.INFO));
        setupLines.add(line("Webhook URL: " + project.getWebhookUrl(), LogLevel.INFO));
        if (req.getDeployHost() != null && !req.getDeployHost().isBlank()) {
            setupLines.add(line("SSH target: " + req.getDeployUsername() + "@" + req.getDeployHost() + ":" + (req.getDeployPort() != null ? req.getDeployPort() : 22), LogLevel.INFO));
        }

        logService.saveLog(project.getId(), LogType.APPLICATION, "Projet configuré et prêt pour CI/CD", LogStatus.SUCCESS,
                mapLogSource(project.getSourceProvider(), project.getCiTool()), "setup-" + UUID.randomUUID(), setupLines);

        createSimpleLog(project, LogType.BUILD, LogStatus.SUCCESS,
                "Pipeline " + project.getCiTool() + " enregistré", "pipeline-config");
    }

    private void createSimpleLog(Project project, LogType type, LogStatus status, String message, String externalId) {
        logService.saveLog(project.getId(), type, message, status,
                mapLogSource(project.getSourceProvider(), project.getCiTool()), externalId,
                List.of(line(message, status == LogStatus.FAILED ? LogLevel.ERROR : LogLevel.INFO)));
    }

    private LogLine line(String content, LogLevel level) {
        LogLine logLine = new LogLine();
        logLine.setContent(content);
        logLine.setLevel(level);
        return logLine;
    }

    private SourceProvider detectSourceProvider(String repositoryUrl) {
        String url = repositoryUrl == null ? "" : repositoryUrl.toLowerCase();
        if (url.contains("gitlab")) return SourceProvider.GITLAB;
        if (url.contains("github")) return SourceProvider.GITHUB;
        return SourceProvider.GENERIC_GIT;
    }

    private CiTool defaultCiTool(SourceProvider sourceProvider) {
        if (sourceProvider == SourceProvider.GITLAB) return CiTool.GITLAB_CI;
        return CiTool.GITHUB_ACTIONS;
    }

    private String defaultWebhookUrl(SourceProvider sourceProvider, CiTool ciTool) {
        if (ciTool == CiTool.JENKINS) return "http://localhost:8081/api/v1/webhooks/jenkins";
        if (sourceProvider == SourceProvider.GITLAB || ciTool == CiTool.GITLAB_CI) return "http://localhost:8081/api/v1/webhooks/gitlab";
        return "http://localhost:8081/api/v1/webhooks/github";
    }

    private PipelineSource mapPipelineSource(CiTool ciTool) {
        if (ciTool == CiTool.JENKINS) return PipelineSource.JENKINS;
        if (ciTool == CiTool.GITLAB_CI) return PipelineSource.GITLAB_CI;
        return PipelineSource.GITHUB_ACTIONS;
    }

    private LogSource mapLogSource(SourceProvider sourceProvider, CiTool ciTool) {
        if (ciTool == CiTool.JENKINS) return LogSource.JENKINS;
        if (sourceProvider == SourceProvider.GITLAB || ciTool == CiTool.GITLAB_CI) return LogSource.GITLAB;
        return LogSource.GITHUB;
    }

    private String slug(String value) {
        if (value == null || value.isBlank()) return "app";
        return value.toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
    }
}
