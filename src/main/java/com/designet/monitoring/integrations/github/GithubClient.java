package com.designet.monitoring.integrations.github;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Component
public class GithubClient {

    private final RestTemplate restTemplate;

    public GithubClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    private HttpEntity<Void> createEntity(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.set("Accept", "application/vnd.github+json");
        headers.set("X-GitHub-Api-Version", "2022-11-28");
        return new HttpEntity<>(headers);
    }

    public boolean testConnection(String baseUrl, String token) {
        try {
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    normalizeBaseUrl(baseUrl) + "/user",
                    HttpMethod.GET,
                    createEntity(token),
                    new ParameterizedTypeReference<>() {}
            );
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            return false;
        }
    }

    public List<Map<String, Object>> getWorkflowsAsMap(String baseUrl, String token, String repoFullName) {
        try {
            String url = normalizeBaseUrl(baseUrl) + "/repos/" + repoFullName + "/actions/workflows";

            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    createEntity(token),
                    new ParameterizedTypeReference<>() {}
            );

            Map<String, Object> body = response.getBody();
            if (body == null) {
                return Collections.emptyList();
            }

            Object workflows = body.get("workflows");
            if (workflows instanceof List<?>) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> result = (List<Map<String, Object>>) workflows;
                return result;
            }

            return Collections.emptyList();
        } catch (HttpClientErrorException e) {
            throw new RuntimeException("GitHub workflows API error: " + e.getStatusCode() + " - " + e.getResponseBodyAsString());
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch GitHub workflows: " + e.getMessage(), e);
        }
    }

    public List<Map<String, Object>> getWorkflowRunsAsMap(String baseUrl, String token, String repoFullName, String workflowId) {
        try {
            String url = normalizeBaseUrl(baseUrl)
                    + "/repos/" + repoFullName + "/actions/workflows/" + workflowId + "/runs";

            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    createEntity(token),
                    new ParameterizedTypeReference<>() {}
            );

            Map<String, Object> body = response.getBody();
            if (body == null) {
                return Collections.emptyList();
            }

            Object workflowRuns = body.get("workflow_runs");
            if (workflowRuns instanceof List<?>) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> result = (List<Map<String, Object>>) workflowRuns;
                return result;
            }

            return Collections.emptyList();
        } catch (HttpClientErrorException e) {
            throw new RuntimeException("GitHub workflow runs API error: " + e.getStatusCode() + " - " + e.getResponseBodyAsString());
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch GitHub workflow runs: " + e.getMessage(), e);
        }
    }

    private String normalizeBaseUrl(String baseUrl) {
        if (baseUrl == null || baseUrl.isBlank()) {
            return "https://api.github.com";
        }
        return baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }
}