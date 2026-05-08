package com.designet.monitoring.webhooks;

import com.designet.monitoring.logs.LogService;
import com.designet.monitoring.logs.LogSource;
import com.designet.monitoring.logs.LogStatus;
import com.designet.monitoring.logs.LogType;
import com.designet.monitoring.projects.Project;
import com.designet.monitoring.projects.ProjectRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;
import java.util.Optional;

@Service
public class WebhookService {
    private static final Logger logger = LoggerFactory.getLogger(WebhookService.class);
    private final ProjectRepository projectRepository;
    private final LogService logService;
    private final WebhookDeliveryRepository webhookDeliveryRepository;
    private final ObjectMapper objectMapper;

    @Value("${app.webhook.github.secret:}")
    private String githubSecret;

    @Value("${app.webhook.gitlab.token:}")
    private String gitlabToken;

    @Value("${app.webhook.jenkins.key:}")
    private String jenkinsKey;

    public WebhookService(ProjectRepository projectRepository, 
                          LogService logService, 
                          WebhookDeliveryRepository webhookDeliveryRepository,
                          ObjectMapper objectMapper) {
        this.projectRepository = projectRepository;
        this.logService = logService;
        this.webhookDeliveryRepository = webhookDeliveryRepository;
        this.objectMapper = objectMapper;
    }

    @Async
    @Retryable(maxAttempts = 3, backoff = @Backoff(delay = 2000))
    public void processGithubWebhook(Map<String, Object> payload, String signature) {
        if (!verifyGithubSignature(payload, signature)) {
            String error = "GitHub Webhook Error: Invalid Signature";
            logger.error(error);
            saveDelivery(WebhookDelivery.Provider.GITHUB, payload, WebhookDelivery.Status.FAILED, error);
            return;
        }
        doProcessGithub(payload);
    }

    @Transactional
    public void doProcessGithub(Map<String, Object> payload) {
        String repositoryUrl = extractRepositoryUrl(payload, "github");
        if (repositoryUrl == null) {
            String error = "GitHub Webhook Error: No repository URL found in payload.";
            logger.error(error);
            saveDelivery(WebhookDelivery.Provider.GITHUB, payload, WebhookDelivery.Status.FAILED, error);
            return;
        }

        Optional<Project> projectOpt = projectRepository.findByRepositoryUrl(repositoryUrl);

        if (projectOpt.isPresent()) {
            Project project = projectOpt.get();
            LogType githubType = inferGitHubLogType(payload);
            logService.saveLog(
                project.getId(),
                githubType,
                "GitHub " + githubType.name().toLowerCase().replace("_", " ") + " webhook event received",
                inferStatus(payload),
                LogSource.GITHUB,
                extractExternalId(payload),
                null
            );
            logger.info("Processed GitHub webhook for project ID: {}", project.getId());
            saveDelivery(WebhookDelivery.Provider.GITHUB, payload, WebhookDelivery.Status.SUCCESS, null);
        } else {
            String error = "GitHub Webhook Error: Project not matching repo URL: " + repositoryUrl;
            logger.warn(error);
            saveDelivery(WebhookDelivery.Provider.GITHUB, payload, WebhookDelivery.Status.FAILED, error);
        }
    }

    @Async
    @Retryable(maxAttempts = 3, backoff = @Backoff(delay = 2000))
    public void processGitlabWebhook(Map<String, Object> payload, String token) {
        if (gitlabToken != null && !gitlabToken.isEmpty() && !gitlabToken.equals(token)) {
            String error = "GitLab Webhook Error: Invalid Token";
            logger.error(error);
            saveDelivery(WebhookDelivery.Provider.GITLAB, payload, WebhookDelivery.Status.FAILED, error);
            return;
        }
        doProcessGitlab(payload);
    }

    @Transactional
    public void doProcessGitlab(Map<String, Object> payload) {
        String repositoryUrl = extractRepositoryUrl(payload, "gitlab");
        if (repositoryUrl == null) {
            String error = "GitLab Webhook Error: No repository URL found in payload.";
            logger.error(error);
            saveDelivery(WebhookDelivery.Provider.GITLAB, payload, WebhookDelivery.Status.FAILED, error);
            return;
        }

        Optional<Project> projectOpt = projectRepository.findByRepositoryUrl(repositoryUrl);
        if (projectOpt.isPresent()) {
            Project project = projectOpt.get();
            LogType gitlabType = inferGitLabLogType(payload);
            logService.saveLog(
                project.getId(),
                gitlabType,
                "GitLab " + gitlabType.name().toLowerCase().replace("_", " ") + " webhook event received",
                inferStatus(payload),
                LogSource.GITLAB,
                extractExternalId(payload),
                null
            );
            logger.info("Processed GitLab webhook for project ID: {}", project.getId());
            saveDelivery(WebhookDelivery.Provider.GITLAB, payload, WebhookDelivery.Status.SUCCESS, null);
        } else {
            String error = "GitLab Webhook Error: Project not matching repo URL: " + repositoryUrl;
            logger.warn(error);
            saveDelivery(WebhookDelivery.Provider.GITLAB, payload, WebhookDelivery.Status.FAILED, error);
        }
    }

    @Async
    @Retryable(maxAttempts = 3, backoff = @Backoff(delay = 2000))
    public void processJenkinsWebhook(Map<String, Object> payload, String apiKey) {
        if (jenkinsKey != null && !jenkinsKey.isEmpty() && !jenkinsKey.equals(apiKey)) {
            String error = "Jenkins Webhook Error: Invalid API Key";
            logger.error(error);
            saveDelivery(WebhookDelivery.Provider.JENKINS, payload, WebhookDelivery.Status.FAILED, error);
            return;
        }
        doProcessJenkins(payload);
    }

    @Transactional
    public void doProcessJenkins(Map<String, Object> payload) {
        String repositoryUrl = extractRepositoryUrl(payload, "jenkins");
        if (repositoryUrl == null) {
            String error = "Jenkins Webhook Error: No repository URL found in payload.";
            logger.error(error);
            saveDelivery(WebhookDelivery.Provider.JENKINS, payload, WebhookDelivery.Status.FAILED, error);
            return;
        }

        Optional<Project> projectOpt = projectRepository.findByRepositoryUrl(repositoryUrl);

        if (projectOpt.isPresent()) {
            Project project = projectOpt.get();
            LogType jenkinsType = inferJenkinsLogType(payload);
            logService.saveLog(
                project.getId(),
                jenkinsType,
                "Jenkins " + jenkinsType.name().toLowerCase().replace("_", " ") + " webhook event received",
                inferStatus(payload),
                LogSource.JENKINS,
                extractExternalId(payload),
                null
            );
            logger.info("Processed Jenkins webhook for project ID: {}", project.getId());
            saveDelivery(WebhookDelivery.Provider.JENKINS, payload, WebhookDelivery.Status.SUCCESS, null);
        } else {
            String error = "Jenkins Webhook Error: Project not matching repo URL: " + repositoryUrl;
            logger.warn(error);
            saveDelivery(WebhookDelivery.Provider.JENKINS, payload, WebhookDelivery.Status.FAILED, error);
        }
    }

    @SuppressWarnings("unchecked")
    @Transactional
    public void retryDelivery(String id) {
        WebhookDelivery delivery = webhookDeliveryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Delivery not found: " + id));

        try {
            Map<String, Object> payload = objectMapper.readValue(delivery.getPayload(), Map.class);
            switch (delivery.getProvider()) {
                case GITHUB -> doProcessGithub(payload);
                case GITLAB -> doProcessGitlab(payload);
                case JENKINS -> doProcessJenkins(payload);
            }
        } catch (Exception e) {
            logger.error("Failed to retry delivery: {}", id, e);
            throw new RuntimeException("Retry failed", e);
        }
    }

    private boolean verifyGithubSignature(Map<String, Object> payload, String signature) {
        if (githubSecret == null || githubSecret.isEmpty()) return true;
        if (signature == null || !signature.startsWith("sha256=")) return false;

        try {
            String jsonPayload = objectMapper.writeValueAsString(payload);
            String computedSignature = "sha256=" + hmacSha256(jsonPayload, githubSecret);
            return MessageDigest.isEqual(signature.getBytes(), computedSignature.getBytes());
        } catch (Exception e) {
            logger.error("Error verifying GitHub signature", e);
            return false;
        }
    }

    private String hmacSha256(String data, String secret) throws Exception {
        Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
        SecretKeySpec secret_key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        sha256_HMAC.init(secret_key);
        byte[] hash = sha256_HMAC.doFinal(data.getBytes(StandardCharsets.UTF_8));
        
        StringBuilder sb = new StringBuilder();
        for (byte b : hash) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private LogType inferGitHubLogType(Map<String, Object> payload) {
        if (payload == null) return LogType.COMMIT;
        if (payload.containsKey("pull_request")) return LogType.PULL_REQUEST;
        if (payload.containsKey("deployment") || payload.containsKey("deployment_status")) return LogType.DEPLOY;
        if (payload.containsKey("workflow_run") || payload.containsKey("check_run")) return LogType.BUILD;
        return LogType.COMMIT;
    }

    private LogType inferGitLabLogType(Map<String, Object> payload) {
        if (payload == null) return LogType.COMMIT;
        String kind = String.valueOf(payload.getOrDefault("object_kind", "")).toLowerCase();
        if (kind.contains("merge_request")) return LogType.PULL_REQUEST;
        if (kind.contains("pipeline") || kind.contains("job") || kind.contains("build")) return LogType.BUILD;
        if (kind.contains("deployment")) return LogType.DEPLOY;
        return LogType.COMMIT;
    }

    private LogType inferJenkinsLogType(Map<String, Object> payload) {
        if (payload == null) return LogType.BUILD;
        String text = String.valueOf(payload).toLowerCase();
        if (text.contains("deploy")) return LogType.DEPLOY;
        return LogType.BUILD;
    }

    private LogStatus inferStatus(Map<String, Object> payload) {
        if (payload == null) return LogStatus.SUCCESS;
        String text = String.valueOf(payload).toLowerCase();
        if (text.contains("failed") || text.contains("failure") || text.contains("error")) return LogStatus.FAILED;
        if (text.contains("running") || text.contains("in_progress") || text.contains("pending")) return LogStatus.RUNNING;
        return LogStatus.SUCCESS;
    }

    private void saveDelivery(WebhookDelivery.Provider provider, Map<String, Object> payload, WebhookDelivery.Status status, String errorMessage) {
        try {
            WebhookDelivery delivery = new WebhookDelivery();
            delivery.setProvider(provider);
            delivery.setStatus(status);
            delivery.setErrorMessage(errorMessage);
            
            try {
                if (payload != null) {
                    delivery.setPayload(objectMapper.writeValueAsString(payload));
                } else {
                    delivery.setPayload("{}");
                }
            } catch (Exception e) {
                delivery.setPayload("{}");
            }
            
            webhookDeliveryRepository.save(delivery);
        } catch (Exception e) {
            logger.error("Failed to save webhook delivery tracking", e);
        }
    }

    @SuppressWarnings("unchecked")
    private String extractRepositoryUrl(Map<String, Object> payload, String provider) {
        if (payload == null) return null;
        try {
            if ("github".equals(provider)) {
                Object repoObj = payload.get("repository");
                if (repoObj instanceof Map) {
                    Map<String, Object> repo = (Map<String, Object>) repoObj;
                    if (repo.containsKey("clone_url")) return String.valueOf(repo.get("clone_url"));
                    if (repo.containsKey("url")) return String.valueOf(repo.get("url"));
                }
            } else if ("jenkins".equals(provider)) {
                if (payload.containsKey("repositoryUrl")) return String.valueOf(payload.get("repositoryUrl"));
                if (payload.containsKey("url")) return String.valueOf(payload.get("url"));
            } else if ("gitlab".equals(provider)) {
                Object projectObj = payload.get("project");
                if (projectObj instanceof Map) {
                    Map<String, Object> project = (Map<String, Object>) projectObj;
                    if (project.containsKey("git_http_url")) return String.valueOf(project.get("git_http_url"));
                    if (project.containsKey("http_url")) return String.valueOf(project.get("http_url"));
                }
            }
        } catch (Exception e) {
            logger.error("Failed to parse repository URL", e);
        }
        return null;
    }

    private String extractExternalId(Map<String, Object> payload) {
         if (payload != null && payload.containsKey("after")) return String.valueOf(payload.get("after"));
         return null;
    }
}
