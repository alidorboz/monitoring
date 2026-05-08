package com.designet.monitoring.logs;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LogLineRepository extends JpaRepository<LogLine, String> {
    List<LogLine> findByLogIdOrderByTimestampAsc(String logId);
}
