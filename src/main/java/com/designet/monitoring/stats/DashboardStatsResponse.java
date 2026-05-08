package com.designet.monitoring.stats;

import java.util.Map;

public class DashboardStatsResponse {
    private long totalLogs;
    private double successRate;
    private double failureRate;
    private Map<String, Long> logsPerProject;
    private Map<String, Long> logsPerDay;
    private Map<String, Long> logsPerSource;
    private Map<String, Long> logsPerType;

    public long getTotalLogs() { return totalLogs; }
    public void setTotalLogs(long totalLogs) { this.totalLogs = totalLogs; }

    public double getSuccessRate() { return successRate; }
    public void setSuccessRate(double successRate) { this.successRate = successRate; }

    public double getFailureRate() { return failureRate; }
    public void setFailureRate(double failureRate) { this.failureRate = failureRate; }

    public Map<String, Long> getLogsPerProject() { return logsPerProject; }
    public void setLogsPerProject(Map<String, Long> logsPerProject) { this.logsPerProject = logsPerProject; }

    public Map<String, Long> getLogsPerDay() { return logsPerDay; }
    public void setLogsPerDay(Map<String, Long> logsPerDay) { this.logsPerDay = logsPerDay; }

    public Map<String, Long> getLogsPerSource() { return logsPerSource; }
    public void setLogsPerSource(Map<String, Long> logsPerSource) { this.logsPerSource = logsPerSource; }

    public Map<String, Long> getLogsPerType() { return logsPerType; }
    public void setLogsPerType(Map<String, Long> logsPerType) { this.logsPerType = logsPerType; }
}
