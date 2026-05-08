package com.designet.monitoring.pipelines;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
@RestController
@RequestMapping("/api/v1/pipelines")
public class PipelineController {
    private final PipelineQueryService pipelineQueryService;
    public PipelineController(PipelineQueryService pipelineQueryService) {
        this.pipelineQueryService = pipelineQueryService;
    }
    @PreAuthorize("hasAnyRole('DEV','ADMIN')")
    @GetMapping("/project/{projectId}/pipelines")
    public List<Pipeline> listPipelinesByProject(@PathVariable String projectId) {
        return pipelineQueryService.listPipelinesByProject(projectId);
    }

    @PreAuthorize("hasAnyRole('DEV','ADMIN')")
    @GetMapping("/{pipelineId}/executions")
    public List<PipelineExecution> listExecutionsByPipeline(@PathVariable String pipelineId) {
        return pipelineQueryService.listExecutionsByPipeline(pipelineId);
    }

}
