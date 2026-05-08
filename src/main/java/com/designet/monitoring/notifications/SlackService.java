package com.designet.monitoring.notifications;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class SlackService {

    private final RestTemplate restTemplate = new RestTemplate();

    @Async
    @Retryable(value = Exception.class, maxAttempts = 3, backoff = @Backoff(delay = 2000))
    public void sendSlackNotification(String webhookUrl, String message) {
        if (webhookUrl == null || webhookUrl.isBlank()) {
            log.warn("Slack webhook URL is empty, skipping notification");
            return;
        }

        log.info("Sending Slack notification to {}", webhookUrl);
        try {
            Map<String, String> payload = new HashMap<>();
            payload.put("text", message);

            restTemplate.postForEntity(webhookUrl, payload, String.class);
            log.info("Slack notification sent successfully");
        } catch (Exception e) {
            log.error("Failed to send Slack notification: {}", e.getMessage());
            throw e;
        }
    }
}
