package com.example.UnifiedAPI.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class PipelineRequest {

    @NotBlank(message = "Name is required")
    private String name ;

    @NotNull(message = "ConnectionID is required")
    private Long connectionId ;

    @NotBlank(message = "Entity type is required")
    private String entityType ;

    private String filters ;

    @NotBlank(message = "Sync Mode is required")
    private String syncMode ;

    private Integer scheduleHours ;

    private String cronExpression ;

    private Long targetEndpointId ;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getConnectionId() {
        return connectionId;
    }

    public void setConnectionId(Long connectionId) {
        this.connectionId = connectionId;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public String getFilters() {
        return filters;
    }

    public void setFilters(String filters) {
        this.filters = filters;
    }

    public String getSyncMode() {
        return syncMode;
    }

    public void setSyncMode(String syncMode) {
        this.syncMode = syncMode;
    }

    public Integer getScheduleHours() {
        return scheduleHours;
    }

    public void setScheduleHours(Integer scheduleHours) {
        this.scheduleHours = scheduleHours;
    }

    public String getCronExpression() {
        return cronExpression;
    }

    public void setCronExpression(String cronExpression) {
        this.cronExpression = cronExpression;
    }

    public Long getTargetEndpointId() {
        return targetEndpointId;
    }

    public void setTargetEndpointId(Long targetEndpointId) {
        this.targetEndpointId = targetEndpointId;
    }
}
