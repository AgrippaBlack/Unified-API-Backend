package com.example.UnifiedAPI.entity;

import com.example.UnifiedAPI.util.EntityType;
import com.example.UnifiedAPI.util.PipelineStatus;
import com.example.UnifiedAPI.util.SyncMode;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "pipelines")
public class Pipeline {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id ;

    @ManyToOne
    @JoinColumn(name = "tenant_id" , nullable = false)
    private Tenant tenant ;

    @Column(nullable=false)
    private String name ;

    @ManyToOne
    @JoinColumn(name="connection_id" , nullable = false)
    private Connection connection ;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false , columnDefinition = "VARCHAR(50)")
    private EntityType entityType;

    @Column(columnDefinition = "TEXT")
    private String filters ;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "VARCHAR(50)")
    private SyncMode syncMode ;

    private Integer scheduleHours ;

    private String cronExpressions ;

    private LocalDateTime lastSyncedAt ;

    private LocalDateTime nextRunAt ;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false , columnDefinition = "VARCHAR(50)")
    private PipelineStatus status ;

    @Column(nullable = false)
    private int currentVersion ;

    @CreationTimestamp
    private LocalDateTime createdAt ;

    @UpdateTimestamp
    private LocalDateTime updatedAt ;

    @ManyToOne
    @JoinColumn(name = "target_endpoint_id")
    private TargetEndpoint targetEndpoint;

    public Pipeline()
    {
        this .currentVersion = 1;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Tenant getTenant() {
        return tenant;
    }

    public void setTenant(Tenant tenant) {
        this.tenant = tenant;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Connection getConnection() {
        return connection;
    }

    public void setConnection(Connection connection) {
        this.connection = connection;
    }

    public EntityType getEntityType() {
        return entityType;
    }

    public void setEntityType(EntityType entityType) {
        this.entityType = entityType;
    }

    public String getFilters() {
        return filters;
    }

    public void setFilters(String filters) {
        this.filters = filters;
    }

    public SyncMode getSyncMode() {
        return syncMode;
    }

    public void setSyncMode(SyncMode syncMode) {
        this.syncMode = syncMode;
    }

    public Integer getScheduleHours() {
        return scheduleHours;
    }

    public void setScheduleHours(Integer scheduleHours) {
        this.scheduleHours = scheduleHours;
    }

    public String getCronExpressions() {
        return cronExpressions;
    }

    public void setCronExpressions(String cronExpressions) {
        this.cronExpressions = cronExpressions;
    }

    public LocalDateTime getLastSyncedAt() {
        return lastSyncedAt;
    }

    public void setLastSyncedAt(LocalDateTime lastSyncedAt) {
        this.lastSyncedAt = lastSyncedAt;
    }

    public LocalDateTime getNextRunAt() {
        return nextRunAt;
    }

    public void setNextRunAt(LocalDateTime nextRunAt) {
        this.nextRunAt = nextRunAt;
    }

    public PipelineStatus getStatus() {
        return status;
    }

    public void setStatus(PipelineStatus status) {
        this.status = status;
    }

    public int getCurrentVersion() {
        return currentVersion;
    }

    public void setCurrentVersion(int currentVersion) {
        this.currentVersion = currentVersion;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Pipeline pipeline = (Pipeline) o;
        return Objects.equals(id, pipeline.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Pipeline{" +
                "id=" + id +
                ", tenant=" + tenant +
                ", name='" + name + '\'' +
                ", connection=" + connection +
                ", entityType=" + entityType +
                ", filters='" + filters + '\'' +
                ", syncMode=" + syncMode +
                ", scheduleHours=" + scheduleHours +
                ", cronExpressions='" + cronExpressions + '\'' +
                ", lastSyncedAt=" + lastSyncedAt +
                ", nextRunAt=" + nextRunAt +
                ", status=" + status +
                ", currentVersion=" + currentVersion +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }

    public TargetEndpoint getTargetEndpoint() {
        return targetEndpoint;
    }

    public void setTargetEndpoint(TargetEndpoint targetEndpoint) {
        this.targetEndpoint = targetEndpoint;
    }
}
