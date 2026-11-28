package com.example.UnifiedAPI.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class SyncRunRecordResponse {

    private Long id ;
    private Long syncRunId;
    private String stage;
    private String rawJson ;
    private String transformedJson ;
    private String errorMessage ;
    private LocalDateTime createdAt ;
    private LocalDateTime updatedAt ;

}
