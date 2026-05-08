package com.designet.monitoring.integrations;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IntegrationRepository extends JpaRepository<Integration, String> {

    List<Integration> findByProjectId(String projectId);

    Optional<Integration> findByProjectIdAndType(String projectId, IntegrationType type);
}