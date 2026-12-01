package com.example.UnifiedAPI.entity;

import com.example.UnifiedAPI.util.SyncRunStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name="sync_runs")
public class SyncRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id ;

    @ManyToOne
    @JoinColumn(name="pipeline_id" , nullable = false)
    private Pipeline pipeline;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false , columnDefinition = "VARCHAR(50)")
    private SyncRunStatus status ;

    private LocalDateTime startedAt ;

    private LocalDateTime completedAt ;

    @Column(nullable = false)
    private int recordsFetched ;

    @Column(nullable = false)
    private int recordsDelivered ;

    @Column(nullable = false)
    private int recordsFailed ;

    @Column(columnDefinition = "TEXT")
    private String errorMessage ;

    @Column(nullable = false)
    private int mappingVersion ;

    @Column(name = "created_at" , nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "last_checked_at")
    private LocalDateTime lastCheckedAt;

    @Column(name = "connector_state" , columnDefinition = "TEXT")
    private String connectorState ;

    @Column(name = "cancellation_requested",nullable = false)
    private boolean cancellationRequested = false;

    @Column(name ="origin_correlation_id" , length = 64)
    private String originCorrelationId;

    public SyncRun()
    {
        recordsDelivered=0;
        recordsFailed=0;
        recordsFetched=0;
        createdAt=LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Pipeline getPipeline() {
        return pipeline;
    }

    public void setPipeline(Pipeline pipeline) {
        this.pipeline = pipeline;
    }

    public SyncRunStatus getStatus() {
        return status;
    }

    public void setStatus(SyncRunStatus status) {
        this.status = status;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public int getRecordsFetched() {
        return recordsFetched;
    }

    public void setRecordsFetched(int recordsFetched) {
        this.recordsFetched = recordsFetched;
    }

    public int getRecordsDelivered() {
        return recordsDelivered;
    }

    public void setRecordsDelivered(int recordsDelivered) {
        this.recordsDelivered = recordsDelivered;
    }

    public int getRecordsFailed() {
        return recordsFailed;
    }

    public void setRecordsFailed(int recordsFailed) {
        this.recordsFailed = recordsFailed;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public int getMappingVersion() {
        return mappingVersion;
    }

    public void setMappingVersion(int mappingVersion) {
        this.mappingVersion = mappingVersion;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getLastCheckedAt() {
        return lastCheckedAt;
    }

    public void setLastCheckedAt(LocalDateTime lastCheckedAt) {
        this.lastCheckedAt = lastCheckedAt;
    }

    public String getConnectorState() {
        return connectorState;
    }

    public void setConnectorState(String connectorState) {
        this.connectorState = connectorState;
    }

    public boolean isCancellationRequested() {
        return cancellationRequested;
    }

    public void setCancellationRequested(boolean cancellationRequested) {
        this.cancellationRequested = cancellationRequested;
    }

    public String getOriginCorrelationId() {
        return originCorrelationId;
    }

    public void setOriginCorrelationId(String originCorrelationId) {
        this.originCorrelationId = originCorrelationId;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        SyncRun syncRun = (SyncRun) o;
        return Objects.equals(id, syncRun.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
