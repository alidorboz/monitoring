package com.designet.monitoring.integrations.jenkins;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import java.util.Map;


import org.springframework.stereotype.Component;

@Component
public class JenkinsClient {
    private final RestTemplate restTemplate;
    public JenkinsClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    public boolean testConnection(String baseUrl, String username, String token){
        String url = baseUrl +"/api/json";
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(username, token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            return false;
        }
    }


public List<Map<String, Object>> getJobsAsMap(String baseUrl, String username, String token) {
    String url = baseUrl + "/api/json?tree=jobs[name,displayName,buildable]";
    HttpHeaders headers = new HttpHeaders();
    headers.setBasicAuth(username, token);
    HttpEntity<Void> entity = new HttpEntity<>(headers);
    
    try {
        ResponseEntity<Map> response = restTemplate.exchange(
            url, HttpMethod.GET, entity, Map.class
        );
        Map<String, Object> body = response.getBody();
        if (body != null && body.containsKey("jobs")) {
            return (List<Map<String, Object>>) body.get("jobs");
        }
    } catch (Exception e) {
        System.err.println("Erreur getJobsAsMap: " + e.getMessage());
    }
    return new ArrayList<>();
}

public Map<String, Object> getJobDetailAsMap(String baseUrl, String username, String token, String jobName) {
    String url = baseUrl + "/job/" + jobName + "/api/json?tree=builds[number,result,timestamp,duration,building]";
    HttpHeaders headers = new HttpHeaders();
    headers.setBasicAuth(username, token);
    HttpEntity<Void> entity = new HttpEntity<>(headers);
    
    try {
        ResponseEntity<Map> response = restTemplate.exchange(
            url, HttpMethod.GET, entity, Map.class
        );
        return response.getBody();
    } catch (Exception e) {
        System.err.println("Erreur getJobDetailAsMap: " + e.getMessage());
    }
    return new HashMap<>();
}
}
