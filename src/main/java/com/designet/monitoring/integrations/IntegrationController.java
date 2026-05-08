package com.designet.monitoring.integrations;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/integrations")
public class IntegrationController {
    private final IntegrationService integrationService;
    public IntegrationController(IntegrationService integrationService) {
        this.integrationService = integrationService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/projects/{projectId}/integration")
    public Integration create(
        @PathVariable String projectId,
        @RequestBody IntegrationCreateRequest req
    ){
        return integrationService.create(projectId, req);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{integrationId}/test")
    public IntegrationTestResponse testConnection(
        @PathVariable String integrationId
    ){
        return integrationService.testConnection(integrationId);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{integrationId}/sync")
    public IntegrationTestResponse sync(
        @PathVariable String integrationId
    ){
        return integrationService.sync(integrationId);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'DEV')")
    @GetMapping("/projects/{projectId}/integrations")
        public List<Integration> listByProject(
            @PathVariable String projectId
        ){
            return integrationService.listByProject(projectId);
        }
    
    
}
