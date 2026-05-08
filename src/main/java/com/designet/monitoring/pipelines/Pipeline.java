package com.designet.monitoring.pipelines;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.Instant;
import jakarta.persistence.*;

@Entity
@Table(
    name ="pipelines",
    uniqueConstraints ={
        @UniqueConstraint(columnNames = {"projectId", "externalId","source"})
    }
)
public class Pipeline {
    @Id
    @GeneratedValue(strategy= GenerationType.UUID)
    private String id;
    @Column(nullable = false)
    private String projectId;
    @Column(nullable = false)
    private String externalId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PipelineSource source;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private boolean enabled;
    @Column(nullable = false , updatable= false)
    private Instant createdAt= Instant.now();
    public Pipeline() {
    }
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getProjectId() {
        return projectId;
    }
    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }
    public String getExternalId() {
        return externalId;
    }
    public void setExternalId(String externalId) {
        this.externalId = externalId;
    }
    public PipelineSource getSource() {
        return source;
    }
    public void setSource(PipelineSource source) {
        this.source = source;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public boolean isEnabled() {
        return enabled;
    }
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
    public Instant getCreatedAt() {
        return createdAt;
    }

}
