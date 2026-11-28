package com.example.UnifiedAPI.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PipelineResponse {

    private Long id ;
    private String name ;
    private Long connectionId ;
    private String connectionName ;
    private String entityType ;
    private String filters ;
    private String syncMode ;
    private Integer scheduleHours ;
    private String cronExpression ;
    private String lastSyncedAt ;
    private String nextRunAt ;
    private String status ;
    private int currentVersion ;
    private String createdAt ;
    private String updatedAt ;
    private Long targetEndpointId ;
    private String targetEndpointName ;

}
