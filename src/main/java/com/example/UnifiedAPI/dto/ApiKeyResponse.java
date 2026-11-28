package com.example.UnifiedAPI.dto;

import java.time.LocalDateTime;

public class ApiKeyResponse {

    private Long id ;
    private String name ;
    private String keyPrefix ;
    private LocalDateTime lastUsedAt ;
    private LocalDateTime expiresAt ;
    private LocalDateTime createdAt ;
    private boolean revoked ;
    private String plainText ;

    public ApiKeyResponse() {
    }

    public ApiKeyResponse(Long id, String name, String keyPrefix, LocalDateTime lastUsedAt, LocalDateTime expiresAt, LocalDateTime createdAt, boolean revoked, String plainText) {
        this.id = id;
        this.name = name;
        this.keyPrefix = keyPrefix;
        this.lastUsedAt = lastUsedAt;
        this.expiresAt = expiresAt;
        this.createdAt = createdAt;
        this.revoked = revoked;
        this.plainText = plainText;
    }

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

    public String getKeyPrefix() {
        return keyPrefix;
    }

    public void setKeyPrefix(String keyPrefix) {
        this.keyPrefix = keyPrefix;
    }

    public LocalDateTime getLastUsedAt() {
        return lastUsedAt;
    }

    public void setLastUsedAt(LocalDateTime lastUsedAt) {
        this.lastUsedAt = lastUsedAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isRevoked() {
        return revoked;
    }

    public void setRevoked(boolean revoked) {
        this.revoked = revoked;
    }

    public String getPlainText() {
        return plainText;
    }

    public void setPlainText(String plainText) {
        this.plainText = plainText;
    }
}
