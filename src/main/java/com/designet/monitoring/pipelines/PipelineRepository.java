package com.designet.monitoring.pipelines;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PipelineRepository extends JpaRepository<Pipeline, String> {
    Optional<Pipeline> findByProjectIdAndExternalIdAndSource(String projectId, String externalId, PipelineSource source);
    List<Pipeline> findByProjectId(String projectId);
}
