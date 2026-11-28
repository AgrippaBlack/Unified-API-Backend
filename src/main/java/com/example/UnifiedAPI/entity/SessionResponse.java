package com.example.UnifiedAPI.entity;

import java.time.LocalDateTime;

public class SessionResponse {
    private String familyId ;
    private String browserName;
    private String osName ;
    private String deviceType ;
    private String ipAddress ;
    private LocalDateTime createdAt ;
    private LocalDateTime lastUsedAt;
    private boolean current ;

    public SessionResponse()
    {

    }

    public SessionResponse(String familyId, String browserName, String osName, String deviceType, String ipAddress, LocalDateTime createdAt, LocalDateTime lastUsedAt , boolean current) {
        this.familyId = familyId;
        this.browserName = browserName;
        this.osName = osName;
        this.deviceType = deviceType;
        this.ipAddress = ipAddress;
        this.createdAt = createdAt;
        this.lastUsedAt = lastUsedAt;
        this.current = current;
    }

    public String getFamilyId() {
        return familyId;
    }

    public void setFamilyId(String familyId) {
        this.familyId = familyId;
    }

    public String getBrowserName() {
        return browserName;
    }

    public void setBrowserName(String browserName) {
        this.browserName = browserName;
    }

    public String getOsName() {
        return osName;
    }

    public void setOsName(String osName) {
        this.osName = osName;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isCurrent() {
        return current;
    }

    public void setCurrent(boolean current) {
        this.current = current;
    }

    public LocalDateTime getLastUsedAt() {
        return lastUsedAt;
    }

    public void setLastUsedAt(LocalDateTime lastUsedAt) {
        this.lastUsedAt = lastUsedAt;
    }
}

