package com.designet.monitoring.pipelines;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import jakarta.persistence.*;

@Entity
@Table(name = "pipeline_executions",
         uniqueConstraints = {
              @UniqueConstraint(columnNames = {"pipelineId", "externalRunId"})
         }
)
public class PipelineExecution {
    @Id
    @GeneratedValue(strategy= GenerationType.UUID)
    private String id;
    @Column(nullable = false)
    private String pipelineId;
    @Column(nullable = false)
    private String externalRunId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ExecutionStatus status;
    @Column(nullable = false)
    private String branchName;
    @Column(nullable = false)
    private String commitSha;
    @Column(nullable = false)
    private String triggeredBy;
    @Column(nullable = false)
    private Instant startedAt;
    @Column
    private Instant finishedAt;
    @Column
    private Long durationSeconds;
    @Column(nullable = false,updatable = false)
    private Instant createdAt = Instant.now();
    public PipelineExecution() {
    }
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getPipelineId() {
        return pipelineId;
    }
    public void setPipelineId(String pipelineId) {
        this.pipelineId = pipelineId;
    }
    public String getExternalRunId() {
        return externalRunId;
    }
    public void setExternalRunId(String externalRunId) {
        this.externalRunId = externalRunId;
    }
    public ExecutionStatus getStatus() {
        return status;
    }
    public void setStatus(ExecutionStatus status) {
        this.status = status;
    }
    public String getBranchName() {
        return branchName;
    }
    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }
    public String getCommitSha() {
        return commitSha;
    }
    public void setCommitSha(String commitSha) {
        this.commitSha = commitSha;
    }
    public String getTriggeredBy() {
        return triggeredBy;
    }
    public void setTriggeredBy(String triggeredBy) {
        this.triggeredBy = triggeredBy;
    }
    public Instant getStartedAt() {
        return startedAt;
    }
    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }
    public Instant getFinishedAt() {
        return finishedAt;
    }
    public void setFinishedAt(Instant finishedAt) {
        this.finishedAt = finishedAt;
    }
    public Long getDurationSeconds() {
        return durationSeconds;
    }
    public void setDurationSeconds(Long durationSeconds) {
        this.durationSeconds = durationSeconds;
    }
    public Instant getCreatedAt() {
        return createdAt;
    }

}
