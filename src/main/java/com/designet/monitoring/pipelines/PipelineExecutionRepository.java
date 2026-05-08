package com.designet.monitoring.pipelines;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
public interface PipelineExecutionRepository extends JpaRepository<PipelineExecution, String> {
    Optional<PipelineExecution> findByPipelineIdAndExternalRunId(String pipelineId, String externalRunId);
    List<PipelineExecution> findByPipelineId(String pipelineId);
    
}
