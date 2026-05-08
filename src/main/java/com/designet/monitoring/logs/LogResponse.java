package com.designet.monitoring.logs;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

public class LogResponse {
    private String id;
    private String projectId;
    private LogType type;
    private String message;
    private LogStatus status;
    private LogSource source;
    private String externalId;
    private Instant createdAt;
    private List<LogLineResponse> lines;

    public LogResponse(Log log) {
        this.id = log.getId();
        if (log.getProject() != null) {
            this.projectId = log.getProject().getId();
        }
        this.type = log.getType();
        this.message = log.getMessage();
        this.status = log.getStatus();
        this.source = log.getSource();
        this.externalId = log.getExternalId();
        this.createdAt = log.getCreatedAt();

        if (log.getLines() != null && !log.getLines().isEmpty()) {
            this.lines = log.getLines().stream()
                    .map(LogLineResponse::new)
                    .collect(Collectors.toList());
        }
    }

    public String getId() { return id; }
    public String getProjectId() { return projectId; }
    public LogType getType() { return type; }
    public String getMessage() { return message; }
    public LogStatus getStatus() { return status; }
    public LogSource getSource() { return source; }
    public String getExternalId() { return externalId; }
    public Instant getCreatedAt() { return createdAt; }
    public List<LogLineResponse> getLines() { return lines; }
}
