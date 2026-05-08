package com.designet.monitoring.projects;

import com.designet.monitoring.deployments.DeploymentServer;
import com.designet.monitoring.deployments.DeploymentServerStatus;
import com.designet.monitoring.logs.Log;
import com.designet.monitoring.logs.LogLevel;
import com.designet.monitoring.logs.LogLine;
import com.designet.monitoring.logs.LogRepository;
import com.designet.monitoring.logs.LogSource;
import com.designet.monitoring.logs.LogStatus;
import com.designet.monitoring.logs.LogType;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
@Order(20)
public class DemoDataSeeder implements CommandLineRunner {
    private final ProjectRepository projectRepository;
    private final LogRepository logRepository;

    public DemoDataSeeder(ProjectRepository projectRepository, LogRepository logRepository) {
        this.projectRepository = projectRepository;
        this.logRepository = logRepository;
    }

    @Override
    public void run(String... args) {
        if (projectRepository.count() > 0) {
            System.out.println("✓ Demo CI/CD projects already exist");
            return;
        }

        Project projectA = project("Projet A", "Application web", "https://github.com/demo/projet-a", "main", SourceProvider.GITHUB, CiTool.JENKINS, ProjectEnvironment.PROD);
        Project projectB = project("Projet B", "Plateforme e-commerce", "https://gitlab.com/demo/projet-b", "develop", SourceProvider.GITLAB, CiTool.GITLAB_CI, ProjectEnvironment.PROD);
        Project projectC = project("Projet C", "Application mobile", "https://github.com/demo/projet-c", "main", SourceProvider.GITHUB, CiTool.GITHUB_ACTIONS, ProjectEnvironment.STAGING);
        Project projectD = project("Projet D", "Outil de reporting", "https://gitlab.com/demo/projet-d", "release", SourceProvider.GITLAB, CiTool.GITLAB_CI, ProjectEnvironment.PROD);
        Project projectE = project("Projet E", "Système interne", "https://gitlab.com/demo/projet-e", "main", SourceProvider.GITLAB, CiTool.JENKINS, ProjectEnvironment.PROD);
        Project projectF = project("Projet F", "Plateforme e-learning", "https://github.com/demo/projet-f", "develop", SourceProvider.GITHUB, CiTool.GITHUB_ACTIONS, ProjectEnvironment.STAGING);
        Project notes = project("Liste de Projet - Notes", "Notes manuscrites importées", "https://github.com/demo/notes-projects", "main", SourceProvider.GITHUB, CiTool.GITHUB_ACTIONS, ProjectEnvironment.DEV);

        List<Project> saved = projectRepository.saveAll(List.of(projectA, projectB, projectC, projectD, projectE, projectF, notes));

        addScenarioLogs(saved.get(0), false, 12);
        addScenarioLogs(saved.get(1), false, 45);
        addScenarioLogs(saved.get(2), false, 120);
        addScenarioLogs(saved.get(3), false, 1440);
        addScenarioLogs(saved.get(4), true, 120);
        addScenarioLogs(saved.get(5), false, 180);
        addScenarioLogs(saved.get(6), false, 10);

        System.out.println("✓ Demo CI/CD projects and logs created");
    }

    private Project project(String name, String description, String repo, String branch, SourceProvider provider, CiTool ciTool, ProjectEnvironment env) {
        Project p = new Project();
        p.setName(name);
        p.setDescription(description);
        p.setRepositoryUrl(repo);
        p.setDefaultBranch(branch);
        p.setSourceProvider(provider);
        p.setCiTool(ciTool);
        p.setEnvironment(env);
        p.setStatus(ProjectStatus.ACTIVE);
        p.setActive(true);
        p.setWebhookUrl(provider == SourceProvider.GITLAB ? "http://localhost:8081/api/v1/webhooks/gitlab" : "http://localhost:8081/api/v1/webhooks/github");
        p.setWebhookSecret("demo-webhook-secret");

        DeploymentServer server = new DeploymentServer();
        server.setName("Serveur production");
        server.setUrl("ssh://root@192.168.1.10:22");
        server.setStatus(DeploymentServerStatus.ACTIVE);
        p.setDeploymentServer(server);
        return p;
    }

    private void addScenarioLogs(Project project, boolean failure, int minutesAgo) {
        LogStatus buildStatus = failure ? LogStatus.FAILED : LogStatus.SUCCESS;
        LogStatus deployStatus = failure ? LogStatus.FAILED : LogStatus.SUCCESS;

        log(project, LogType.COMMIT, LogStatus.SUCCESS, source(project), "fix: correction bug authentification", "commit-" + project.getName(), minutesAgo + 35,
                "Commit reçu depuis " + source(project),
                "Auteur: John Doe",
                "Branche: " + project.getDefaultBranch());

        log(project, LogType.PULL_REQUEST, LogStatus.SUCCESS, source(project), "PR #25: Ajout module paiement", "pr-25-" + project.getName(), minutesAgo + 25,
                "Pull request mergée",
                "Review validée par Jane Smith");

        log(project, LogType.BUILD, buildStatus, project.getCiTool() == CiTool.JENKINS ? LogSource.JENKINS : source(project), failure ? "Build failed: tests unitaires cassés" : "Build completed successfully", "build-" + project.getName(), minutesAgo + 12,
                "Installing dependencies",
                failure ? "Unit test AuthServiceTest failed" : "Running tests: 42 passed",
                failure ? "Build stopped with exit code 1" : "Artifact generated successfully");

        log(project, LogType.DEPLOY, deployStatus, LogSource.DEPLOY_SERVER, failure ? "Deployment failed: service restart crashed" : "Deployment succeeded on production server", "deploy-" + project.getName(), minutesAgo,
                "Connecting to 192.168.1.10 via SSH",
                "Pulling latest code",
                failure ? "systemctl restart failed" : "Service restarted successfully");

        log(project, LogType.APPLICATION, failure ? LogStatus.FAILED : LogStatus.SUCCESS, LogSource.DEPLOY_SERVER, failure ? "Application log: NullPointerException on /api/auth" : "Application healthcheck passed", "app-" + project.getName(), Math.max(1, minutesAgo - 2),
                failure ? "ERROR NullPointerException AuthController" : "HTTP 200 /actuator/health",
                failure ? "Rollback recommended" : "CPU 18%, RAM 42%");
    }

    private LogSource source(Project project) {
        return project.getSourceProvider() == SourceProvider.GITLAB ? LogSource.GITLAB : LogSource.GITHUB;
    }

    private void log(Project project, LogType type, LogStatus status, LogSource source, String message, String externalId, int minutesAgo, String... lines) {
        Log log = new Log();
        log.setProject(project);
        log.setType(type);
        log.setStatus(status);
        log.setSource(source);
        log.setMessage(message);
        log.setExternalId(externalId.replaceAll("\\s+", "-").toLowerCase());
        log.setCreatedAt(Instant.now().minus(minutesAgo, ChronoUnit.MINUTES));

        for (String lineText : lines) {
            LogLine line = new LogLine();
            line.setContent(lineText);
            line.setLevel(status == LogStatus.FAILED && lineText.toLowerCase().contains("failed") ? LogLevel.ERROR : LogLevel.INFO);
            log.addLine(line);
        }
        logRepository.save(log);
    }
}
