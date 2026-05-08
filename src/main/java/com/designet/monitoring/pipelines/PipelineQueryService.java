package com.designet.monitoring.pipelines;

import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class PipelineQueryService {
    private final PipelineRepository pipelineRepository;
    private final PipelineExecutionRepository pipelineExecutionRepository;
    public PipelineQueryService(PipelineRepository pipelineRepository, PipelineExecutionRepository pipelineExecutionRepository) {
        this.pipelineRepository = pipelineRepository;
        this.pipelineExecutionRepository = pipelineExecutionRepository;
    }
    public List<Pipeline> listPipelinesByProject(String projectId) {
        return pipelineRepository.findByProjectId(projectId);
    }
    public List<PipelineExecution> listExecutionsByPipeline(String pipelineId) {
        return pipelineExecutionRepository.findByPipelineId(pipelineId);
    } 

}
