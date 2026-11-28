package com.example.UnifiedAPI.dto;

public class TargetEndpointResponse {

    private Long id ;
    private String name ;
    private String type;

    private String url;
    private String method;
    private String payloadFormat;
    private String customHeaders;
    private String authType;

    private String fileFormat;
    private String fileNamePattern ;

    private boolean isValidated ;
    private String lastValidatedAt;
    private String status ;
    private String createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getPayloadFormat() {
        return payloadFormat;
    }

    public void setPayloadFormat(String payloadFormat) {
        this.payloadFormat = payloadFormat;
    }

    public String getCustomHeaders() {
        return customHeaders;
    }

    public void setCustomHeaders(String customHeaders) {
        this.customHeaders = customHeaders;
    }

    public String getAuthType() {
        return authType;
    }

    public void setAuthType(String authType) {
        this.authType = authType;
    }

    public String getFileFormat() {
        return fileFormat;
    }

    public void setFileFormat(String fileFormat) {
        this.fileFormat = fileFormat;
    }

    public String getFileNamePatter() {
        return fileNamePattern;
    }

    public void setFileNamePatter(String fileNamePatter) {
        this.fileNamePattern = fileNamePatter;
    }

    public boolean isValidated() {
        return isValidated;
    }

    public void setValidated(boolean validated) {
        isValidated = validated;
    }

    public String getLastValidatedAt() {
        return lastValidatedAt;
    }

    public void setLastValidatedAt(String lastValidatedAt) {
        this.lastValidatedAt = lastValidatedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public TargetEndpointResponse(Long id, String name, String type, String url, String method, String payloadFormat, String customeHeaders, String authType, String fileFormat, String fileNamePattern, boolean isValidated, String lastValidatedAt, String status, String createdAt) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.url = url;
        this.method = method;
        this.payloadFormat = payloadFormat;
        this.customHeaders = customeHeaders;
        this.authType = authType;
        this.fileFormat = fileFormat;
        this.fileNamePattern = fileNamePattern;
        this.isValidated = isValidated;
        this.lastValidatedAt = lastValidatedAt;
        this.status = status;
        this.createdAt = createdAt;
    }
}
