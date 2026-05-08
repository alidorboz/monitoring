package com.designet.monitoring.integrations;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class IntegrationCreateRequest {
    @NotNull
    public IntegrationType type;
    @NotBlank
    public String baseUrl;
    @NotBlank
    public String username;
    @NotBlank
    public String secretRef;
    
}
