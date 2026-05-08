package com.designet.monitoring.logs;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1")
public class LogController {

    private final LogService logService;

    public LogController(LogService logService) {
        this.logService = logService;
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'DEV')")
    @PostMapping("/logs")
    public LogResponse createLog(@Valid @RequestBody LogCreateRequest request) {
        List<LogLine> lines = request.getLines() == null ? List.of() : request.getLines().stream()
                .filter(line -> line.getContent() != null && !line.getContent().isBlank())
                .map(line -> {
                    LogLine logLine = new LogLine();
                    logLine.setContent(line.getContent());
                    logLine.setLevel(line.getLevel() != null ? line.getLevel() : LogLevel.INFO);
                    return logLine;
                })
                .collect(Collectors.toList());

        return new LogResponse(logService.saveLog(
                request.getProjectId(),
                request.getType(),
                request.getMessage(),
                request.getStatus(),
                request.getSource(),
                request.getExternalId(),
                lines
        ));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'DEV')")
    @GetMapping("/logs")
    public List<LogResponse> filterLogs(
            @RequestParam(required = false) LogType type,
            @RequestParam(required = false) LogStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate) {
        
        return logService.filterLogs(type, status, startDate, endDate)
                .stream()
                .map(LogResponse::new)
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'DEV')")
    @GetMapping("/logs/search")
    public Page<LogResponse> searchLogs(
            @RequestParam(required = false) String keyword,
            Pageable pageable) {
        return logService.searchLogs(keyword, pageable).map(LogResponse::new);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'DEV')")
    @GetMapping("/logs/stats")
    public Map<String, Object> getStats() {
        return logService.getLogStats();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'DEV')")
    @GetMapping("/logs/{id}")
    public LogResponse getLogDetails(@PathVariable String id) {
        return new LogResponse(logService.getLogDetails(id));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'DEV')")
    @GetMapping("/projects/{projectId}/logs")
    public List<LogResponse> getLogsByProject(@PathVariable String projectId) {
        return logService.getLogsByProject(projectId)
                .stream()
                .map(LogResponse::new)
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'DEV')")
    @GetMapping("/projects/{projectId}/logs/paginated")
    public Page<LogResponse> getLogsByProjectPaginated(
            @PathVariable String projectId,
            Pageable pageable) {
        return logService.getLogsByProjectPaginated(projectId, pageable).map(LogResponse::new);
    }
}