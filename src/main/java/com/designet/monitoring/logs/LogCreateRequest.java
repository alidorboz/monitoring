package com.designet.monitoring.logs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

public class LogCreateRequest {
    @NotBlank(message = "projectId is required")
    private String projectId;

    @NotNull(message = "type is required")
    private LogType type = LogType.APPLICATION;

    @NotBlank(message = "message is required")
    private String message;

    @NotNull(message = "status is required")
    private LogStatus status = LogStatus.RUNNING;

    private LogSource source = LogSource.DEPLOY_SERVER;
    private String externalId;
    private List<Line> lines = new ArrayList<>();

    public static class Line {
        private String content;
        private LogLevel level = LogLevel.INFO;

        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }

        public LogLevel getLevel() { return level; }
        public void setLevel(LogLevel level) { this.level = level; }
    }

    public String getProjectId() { return projectId; }
    public void setProjectId(String projectId) { this.projectId = projectId; }

    public LogType getType() { return type; }
    public void setType(LogType type) { this.type = type; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LogStatus getStatus() { return status; }
    public void setStatus(LogStatus status) { this.status = status; }

    public LogSource getSource() { return source; }
    public void setSource(LogSource source) { this.source = source; }

    public String getExternalId() { return externalId; }
    public void setExternalId(String externalId) { this.externalId = externalId; }

    public List<Line> getLines() { return lines; }
    public void setLines(List<Line> lines) { this.lines = lines; }
}
