package com.example.UnifiedAPI.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Map;

@Getter
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SyncRunResponse {

    private Long id ;
    private Long pipelineId ;
    private String pipelineName ;
    private String status ;
    private String startedAt ;
    private String completedAt ;
    private int recordsFetched ;
    private int recordsDelivered ;
    private int recordsFailed ;
    private String errorMessage ;
    private int mappingVersion ;
    private Long durationSeconds;
    private String lastChecked;
    private Map<String,Long> stageCounts;

}
