package com.designet.monitoring.webhooks;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/webhooks")
public class WebhookController {

    private final WebhookService webhookService;
    private final WebhookDeliveryRepository webhookDeliveryRepository;

    public WebhookController(WebhookService webhookService, WebhookDeliveryRepository webhookDeliveryRepository) {
        this.webhookService = webhookService;
        this.webhookDeliveryRepository = webhookDeliveryRepository;
    }

    @PostMapping("/github")
    public ResponseEntity<String> handleGithubWebhook(
            @RequestBody Map<String, Object> payload,
            @RequestHeader(value = "X-Hub-Signature-256", required = false) String signature) {
        webhookService.processGithubWebhook(payload, signature);
        return ResponseEntity.ok("GitHub Webhook received");
    }

    @PostMapping("/jenkins")
    public ResponseEntity<String> handleJenkinsWebhook(
            @RequestBody Map<String, Object> payload,
            @RequestHeader(value = "X-Api-Key", required = false) String apiKey) {
        webhookService.processJenkinsWebhook(payload, apiKey);
        return ResponseEntity.ok("Jenkins Webhook received");
    }

    @PostMapping("/gitlab")
    public ResponseEntity<String> handleGitlabWebhook(
            @RequestBody Map<String, Object> payload,
            @RequestHeader(value = "X-Gitlab-Token", required = false) String token) {
        webhookService.processGitlabWebhook(payload, token);
        return ResponseEntity.ok("GitLab Webhook received");
    }

    @GetMapping("/deliveries")
    @PreAuthorize("hasAnyRole('ADMIN', 'DEV')")
    public ResponseEntity<List<WebhookDelivery>> getAllDeliveries() {
        return ResponseEntity.ok(webhookDeliveryRepository.findAll());
    }

    @PostMapping("/deliveries/{id}/retry")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> retryDelivery(@PathVariable String id) {
        webhookService.retryDelivery(id);
        return ResponseEntity.ok("Retry triggered successfully");
    }
}
