package com.designet.monitoring.logs;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface LogRepository extends JpaRepository<Log, String>, JpaSpecificationExecutor<Log> {
    List<Log> findByProjectIdOrderByCreatedAtDesc(String projectId);
    
    Page<Log> findByProjectId(String projectId, Pageable pageable);

    long countByStatus(LogStatus status);

    @Query("SELECT l.project.name as projectName, COUNT(l) as logCount FROM Log l GROUP BY l.project.name")
    List<Object[]> countLogsPerProject();

    @Query("SELECT l.type as logType, COUNT(l) as logCount FROM Log l GROUP BY l.type")
    List<Object[]> countLogsPerType();

    @Query("SELECT FUNCTION('DATE', l.createdAt) as logDate, COUNT(l) as logCount FROM Log l GROUP BY FUNCTION('DATE', l.createdAt) ORDER BY logDate DESC")
    List<Object[]> countLogsPerDay();

    @Query("SELECT l.source as logSource, COUNT(l) as logCount FROM Log l GROUP BY l.source")
    List<Object[]> countLogsPerSource();

    long countByStatusAndCreatedAtBetween(LogStatus status, Instant start, Instant end);
    
    long countByCreatedAtBetween(Instant start, Instant end);

    Page<Log> findByMessageContainingIgnoreCase(String keyword, Pageable pageable);

    void deleteByCreatedAtBefore(Instant date);
}
