package com.designet.monitoring.logs;

import java.time.Instant;

public class LogLineResponse {
    private String id;
    private String content;
    private LogLevel level;
    private Instant timestamp;

    public LogLineResponse(LogLine line) {
        this.id = line.getId();
        this.content = line.getContent();
        this.level = line.getLevel();
        this.timestamp = line.getTimestamp();
    }

    public String getId() { return id; }
    public String getContent() { return content; }
    public LogLevel getLevel() { return level; }
    public Instant getTimestamp() { return timestamp; }
}
