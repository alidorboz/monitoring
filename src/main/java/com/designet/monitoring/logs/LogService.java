package com.designet.monitoring.logs;

import com.designet.monitoring.projects.Project;
import com.designet.monitoring.projects.ProjectRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

import jakarta.persistence.criteria.Predicate;
import org.springframework.context.ApplicationEventPublisher;
import java.util.ArrayList;

@Service
public class LogService {
    private final LogRepository logRepository;
    private final LogLineRepository logLineRepository;
    private final ProjectRepository projectRepository;
    private final ApplicationEventPublisher eventPublisher;

    public LogService(LogRepository logRepository, LogLineRepository logLineRepository, ProjectRepository projectRepository, ApplicationEventPublisher eventPublisher) {
        this.logRepository = logRepository;
        this.logLineRepository = logLineRepository;
        this.projectRepository = projectRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Log saveLog(String projectId, LogType type, String message, LogStatus status, LogSource source, String externalId, List<LogLine> lines) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        Log log = new Log();
        log.setProject(project);
        log.setType(type);
        log.setMessage(message);
        log.setStatus(status);
        log.setSource(source);
        log.setExternalId(externalId);

        if (lines != null) {
            for (LogLine line : lines) {
                log.addLine(line);
            }
        }

        Log savedLog = logRepository.save(log);
        
        // Trigger notification check dynamically for ERROR or DEPLOY
        eventPublisher.publishEvent(savedLog);
        
        return savedLog;
    }

    @Transactional(readOnly = true)
    public List<Log> getLogsByProject(String projectId) {
        return logRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
    }

    @Transactional(readOnly = true)
    public Page<Log> getLogsByProjectPaginated(String projectId, Pageable pageable) {
        return logRepository.findByProjectId(projectId, pageable);
    }

    @Transactional(readOnly = true)
    public List<Log> filterLogs(LogType type, LogStatus status, Instant startDate, Instant endDate) {
        return logRepository.findAll((root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (type != null) {
                predicates.add(criteriaBuilder.equal(root.get("type"), type));
            }
            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }
            if (startDate != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createdAt"), startDate));
            }
            if (endDate != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("createdAt"), endDate));
            }
            query.orderBy(criteriaBuilder.desc(root.get("createdAt")));
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        });
    }

    @Transactional(readOnly = true)
    public Page<Log> searchLogs(String keyword, Pageable pageable) {
        if (keyword == null || keyword.isBlank()) {
            return logRepository.findAll(pageable);
        }
        return logRepository.findByMessageContainingIgnoreCase(keyword, pageable);
    }

    @Transactional(readOnly = true)
    public Log getLogDetails(String logId) {
        Log log = logRepository.findById(logId)
                .orElseThrow(() -> new RuntimeException("Log not found"));
        log.getLines().size(); 
        return log;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getLogStats() {
        long total = logRepository.count();
        long success = logRepository.countByStatus(LogStatus.SUCCESS);
        long failed = logRepository.countByStatus(LogStatus.FAILED);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalLogs", total);
        stats.put("successRate", total > 0 ? (double) success / total * 100 : 0);
        stats.put("failedRate", total > 0 ? (double) failed / total * 100 : 0);
        
        List<Map<String, Object>> projects = new ArrayList<>();
        logRepository.countLogsPerProject().forEach(obj -> {
            Map<String, Object> p = new HashMap<>();
            p.put("name", obj[0]);
            p.put("count", obj[1]);
            projects.add(p);
        });
        stats.put("logsPerProject", projects);

        List<Map<String, Object>> types = new ArrayList<>();
        logRepository.countLogsPerType().forEach(obj -> {
            Map<String, Object> t = new HashMap<>();
            t.put("type", obj[0]);
            t.put("count", obj[1]);
            types.add(t);
        });
        stats.put("logsPerType", types);

        return stats;
    }

    @Transactional
    public void cleanupOldLogs() {
        Instant ninetyDaysAgo = Instant.now().minus(90, ChronoUnit.DAYS);
        logRepository.deleteByCreatedAtBefore(ninetyDaysAgo);
    }
}
