package com.example.UnifiedAPI.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
public class OAuthState {

    @Id
    @Column(length = 64)
    private String state ;

    @Column(name="user_id" , nullable = false)
    private Long userId ;

    @Column(name = "tenant_id" , nullable = false)
    private Long tenantId ;

    @Column(name = "connector_slug" , nullable = false , length = 100)
    private String connectorSlug;

    @Column(name="created_at" , nullable = false)
    private LocalDateTime createdAt ;

    @Column(name="expires_at" , nullable = false)
    private LocalDateTime expiresAt ;

    @Column(nullable = false)
    private boolean consumed ;

    @Column(name = "consumed_at")
    private LocalDateTime consumedAt ;

    @Column(name="code_verifier" , length = 128)
    private String codeVerifier ;

    public boolean isExpired()
    {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    public void markConsumed()
    {
        this.consumed=true;
        this.consumedAt=LocalDateTime.now();
    }



    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getTenantId() {
        return tenantId;
    }

    public void setTenantId(Long tenantId) {
        this.tenantId = tenantId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public boolean isConsumed() {
        return consumed;
    }

    public void setConsumed(boolean consumed) {
        this.consumed = consumed;
    }

    public LocalDateTime getConsumedAt() {
        return consumedAt;
    }

    public void setConsumedAt(LocalDateTime consumedAt) {
        this.consumedAt = consumedAt;
    }

    public String getConnectorSlug() {
        return connectorSlug;
    }

    public void setConnectorSlug(String connectorSlug) {
        this.connectorSlug = connectorSlug;
    }

    public String getCodeVerifier() {
        return codeVerifier;
    }

    public void setCodeVerifier(String codeVerifier) {
        this.codeVerifier = codeVerifier;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        OAuthState that = (OAuthState) o;
        return Objects.equals(state, that.state);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(state);
    }
}
