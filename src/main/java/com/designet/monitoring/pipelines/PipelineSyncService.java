package com.designet.monitoring.pipelines;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.designet.monitoring.integrations.Integration;
import com.designet.monitoring.integrations.IntegrationRepository;
import com.designet.monitoring.integrations.IntegrationStatus;
import com.designet.monitoring.integrations.IntegrationType;
import com.designet.monitoring.integrations.github.GithubClient;
import com.designet.monitoring.integrations.jenkins.JenkinsClient;
import com.designet.monitoring.projects.ProjectResponse;
import com.designet.monitoring.projects.ProjectService;

@Service
public class PipelineSyncService {

    private final IntegrationRepository integrationRepository;
    private final PipelineRepository pipelineRepository;
    private final PipelineExecutionRepository executionRepository;
    private final GithubClient githubClient;
    private final JenkinsClient jenkinsClient;
    private final ProjectService projectService;

    public PipelineSyncService(
            IntegrationRepository integrationRepository,
            PipelineRepository pipelineRepository,
            PipelineExecutionRepository executionRepository,
            GithubClient githubClient,
            JenkinsClient jenkinsClient,
            ProjectService projectService
    ) {
        this.integrationRepository = integrationRepository;
        this.pipelineRepository = pipelineRepository;
        this.executionRepository = executionRepository;
        this.githubClient = githubClient;
        this.jenkinsClient = jenkinsClient;
        this.projectService = projectService;
    }

    public void syncIntegration(String integrationId) {
        Integration integration = integrationRepository.findById(integrationId)
                .orElseThrow(() -> new RuntimeException("Integration not found"));

        if (integration.getStatus() != IntegrationStatus.OK) {
            throw new RuntimeException("Integration is not connected");
        }

        if (integration.getType() == IntegrationType.GITHUB) {
            syncGithubPipelines(integration);
        } else if (integration.getType() == IntegrationType.JENKINS) {
            syncJenkinsPipelines(integration);
        } else {
            throw new RuntimeException("Unsupported integration type: " + integration.getType());
        }

        integration.setLastSyncAt(Instant.now());
        integrationRepository.save(integration);
    }

    private void syncGithubPipelines(Integration integration) {
        ProjectResponse project = projectService.getById(integration.getProjectId());

        String[] repoInfo = extractOwnerRepo(project.getRepositoryUrl());
        String owner = repoInfo[0];
        String repo = repoInfo[1];
        String repoFullName = owner + "/" + repo;

        List<Map<String, Object>> workflows = githubClient.getWorkflowsAsMap(
                integration.getBaseUrl(),
                integration.getSecretRef(),
                repoFullName
        );

        if (workflows == null || workflows.isEmpty()) {
            throw new RuntimeException("No GitHub workflows found for repository: " + repoFullName);
        }

        for (Map<String, Object> workflow : workflows) {
            String workflowId = String.valueOf(workflow.get("id"));
            String workflowName = String.valueOf(workflow.getOrDefault("name", "Unnamed Workflow"));

            Pipeline pipeline = pipelineRepository
                    .findByProjectIdAndExternalIdAndSource(
                            integration.getProjectId(),
                            workflowId,
                            PipelineSource.GITHUB_ACTIONS
                    )
                    .orElseGet(() -> {
                        Pipeline p = new Pipeline();
                        p.setProjectId(integration.getProjectId());
                        p.setExternalId(workflowId);
                        p.setSource(PipelineSource.GITHUB_ACTIONS);
                        return p;
                    });

            pipeline.setName(workflowName);
            pipeline.setEnabled(true);
            pipelineRepository.save(pipeline);

            List<Map<String, Object>> runs = githubClient.getWorkflowRunsAsMap(
                    integration.getBaseUrl(),
                    integration.getSecretRef(),
                    repoFullName,
                    workflowId
            );

            if (runs != null) {
                for (Map<String, Object> run : runs) {
                    saveGithubRun(pipeline, run);
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void saveGithubRun(Pipeline pipeline, Map<String, Object> run) {
        String runId = String.valueOf(run.get("id"));
        String status = asString(run.get("status"));
        String conclusion = asString(run.get("conclusion"));
        String branch = asString(run.get("head_branch"));
        String commit = asString(run.get("head_sha"));

        String triggeredBy = "unknown";
        Object actorObj = run.get("actor");
        if (actorObj instanceof Map<?, ?> actorMap) {
            Object login = actorMap.get("login");
            if (login != null) {
                triggeredBy = login.toString();
            }
        }

        String startedAtStr = asString(run.get("run_started_at"));
        if (startedAtStr == null) {
            startedAtStr = asString(run.get("created_at"));
        }

        String completedAtStr = asString(run.get("completed_at"));
        if (completedAtStr == null && "completed".equalsIgnoreCase(status)) {
            completedAtStr = asString(run.get("updated_at"));
        }

        PipelineExecution execution = executionRepository
                .findByPipelineIdAndExternalRunId(pipeline.getId(), runId)
                .orElseGet(() -> {
                    PipelineExecution e = new PipelineExecution();
                    e.setPipelineId(pipeline.getId());
                    e.setExternalRunId(runId);
                    return e;
                });

        execution.setStatus(mapGithubStatus(status, conclusion));
        execution.setBranchName(branch != null ? branch : "main");
        execution.setCommitSha(commit != null ? commit : "unknown");
        execution.setTriggeredBy(triggeredBy);

        Instant startedAt = parseInstant(startedAtStr);
        Instant finishedAt = parseInstant(completedAtStr);

        execution.setStartedAt(startedAt);
        execution.setFinishedAt(finishedAt);

        if (startedAt != null && finishedAt != null) {
            long duration = finishedAt.getEpochSecond() - startedAt.getEpochSecond();
            execution.setDurationSeconds(Math.max(duration, 0));
        } else {
            execution.setDurationSeconds(null);
        }

        executionRepository.save(execution);
    }

    private ExecutionStatus mapGithubStatus(String status, String conclusion) {
        if (status == null) {
            return ExecutionStatus.FAILED;
        }

        if ("completed".equalsIgnoreCase(status)) {
            if ("success".equalsIgnoreCase(conclusion)) return ExecutionStatus.SUCCESS;
            if ("cancelled".equalsIgnoreCase(conclusion)) return ExecutionStatus.CANCELED;
            return ExecutionStatus.FAILED;
        }

        if ("in_progress".equalsIgnoreCase(status)
                || "queued".equalsIgnoreCase(status)
                || "waiting".equalsIgnoreCase(status)
                || "requested".equalsIgnoreCase(status)
                || "pending".equalsIgnoreCase(status)) {
            return ExecutionStatus.RUNNING;
        }

        return ExecutionStatus.FAILED;
    }

    @SuppressWarnings("unchecked")
    private void syncJenkinsPipelines(Integration integration) {
        List<Map<String, Object>> jobs = jenkinsClient.getJobsAsMap(
                integration.getBaseUrl(),
                integration.getUsername(),
                integration.getSecretRef()
        );

        if (jobs == null || jobs.isEmpty()) {
            throw new RuntimeException("No Jenkins jobs found");
        }

        for (Map<String, Object> job : jobs) {
            String jobName = asString(job.get("name"));
            String displayName = asString(job.get("displayName"));
            Boolean buildable = (job.get("buildable") instanceof Boolean b) ? b : Boolean.TRUE;

            if (jobName == null || jobName.isBlank()) {
                continue;
            }

            Pipeline pipeline = pipelineRepository
                    .findByProjectIdAndExternalIdAndSource(
                            integration.getProjectId(),
                            jobName,
                            PipelineSource.JENKINS
                    )
                    .orElseGet(() -> {
                        Pipeline p = new Pipeline();
                        p.setProjectId(integration.getProjectId());
                        p.setExternalId(jobName);
                        p.setSource(PipelineSource.JENKINS);
                        return p;
                    });

            pipeline.setName(displayName != null ? displayName : jobName);
            pipeline.setEnabled(Boolean.TRUE.equals(buildable));
            pipelineRepository.save(pipeline);

            Map<String, Object> jobDetail = jenkinsClient.getJobDetailAsMap(
                    integration.getBaseUrl(),
                    integration.getUsername(),
                    integration.getSecretRef(),
                    jobName
            );

            if (jobDetail == null) {
                continue;
            }

            List<Map<String, Object>> builds = (List<Map<String, Object>>) jobDetail.get("builds");
            if (builds != null) {
                for (Map<String, Object> build : builds) {
                    saveJenkinsBuild(pipeline, build);
                }
            }
        }
    }

    private void saveJenkinsBuild(Pipeline pipeline, Map<String, Object> build) {
        Object numberObj = build.get("number");
        if (!(numberObj instanceof Number numberValue)) {
            return;
        }

        String externalRunId = String.valueOf(numberValue.intValue());
        String result = asString(build.get("result"));
        Long timestamp = build.get("timestamp") instanceof Number ts ? ts.longValue() : null;
        Long durationMs = build.get("duration") instanceof Number dur ? dur.longValue() : null;
        boolean building = build.get("building") instanceof Boolean b && b;

        PipelineExecution execution = executionRepository
                .findByPipelineIdAndExternalRunId(pipeline.getId(), externalRunId)
                .orElseGet(() -> {
                    PipelineExecution e = new PipelineExecution();
                    e.setPipelineId(pipeline.getId());
                    e.setExternalRunId(externalRunId);
                    return e;
                });

        execution.setStatus(mapJenkinsStatus(building, result));
        execution.setBranchName("main");
        execution.setCommitSha("unknown");
        execution.setTriggeredBy("jenkins");

        Instant startedAt = (timestamp != null) ? Instant.ofEpochMilli(timestamp) : null;
        execution.setStartedAt(startedAt);

        if (startedAt != null && durationMs != null && durationMs > 0) {
            execution.setDurationSeconds(durationMs / 1000L);
            execution.setFinishedAt(startedAt.plusMillis(durationMs));
        } else {
            execution.setFinishedAt(null);
            execution.setDurationSeconds(null);
        }

        executionRepository.save(execution);
    }

    private ExecutionStatus mapJenkinsStatus(boolean building, String result) {
        if (building) return ExecutionStatus.RUNNING;
        if (result == null) return ExecutionStatus.RUNNING;

        return switch (result.toUpperCase()) {
            case "SUCCESS" -> ExecutionStatus.SUCCESS;
            case "FAILURE", "UNSTABLE" -> ExecutionStatus.FAILED;
            case "ABORTED" -> ExecutionStatus.CANCELED;
            default -> ExecutionStatus.FAILED;
        };
    }

    private Instant parseInstant(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Instant.parse(value);
        } catch (Exception e) {
            return null;
        }
    }

    private String[] extractOwnerRepo(String repositoryUrl) {
        if (repositoryUrl == null || repositoryUrl.isBlank()) {
            throw new RuntimeException("Repository URL is empty");
        }

        String cleanUrl = repositoryUrl.trim();

        if (cleanUrl.endsWith(".git")) {
            cleanUrl = cleanUrl.substring(0, cleanUrl.length() - 4);
        }

        cleanUrl = cleanUrl.replace("https://", "")
                           .replace("http://", "")
                           .replace("www.", "");

        if (cleanUrl.startsWith("github.com/")) {
            cleanUrl = cleanUrl.substring("github.com/".length());
        }

        String[] parts = cleanUrl.split("/");
        if (parts.length < 2 || parts[0].isBlank() || parts[1].isBlank()) {
            throw new RuntimeException("Invalid GitHub repository URL: " + repositoryUrl);
        }

        return new String[]{parts[0], parts[1]};
    }

    private String asString(Object value) {
        return value != null ? value.toString() : null;
    }
}