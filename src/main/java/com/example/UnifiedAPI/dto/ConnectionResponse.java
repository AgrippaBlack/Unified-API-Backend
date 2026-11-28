package com.example.UnifiedAPI.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ConnectionResponse {

    private Long id;
    private Long connectorDefinitionId;
    private String connectorSlug;
    private String connectorName;
    private String status;
    private String connectedAt;
    private boolean tokenExpired;

}
