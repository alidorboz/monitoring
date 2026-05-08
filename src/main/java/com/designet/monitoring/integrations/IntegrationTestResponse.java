package com.designet.monitoring.integrations;

public class IntegrationTestResponse {

    public boolean success;
    public String message;
    public String status;

    public IntegrationTestResponse(boolean success, String message, String status) {
        this.success = success;
        this.message = message;
        this.status = status;
    }
}