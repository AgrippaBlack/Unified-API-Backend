package com.example.UnifiedAPI.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name="refresh_tokens")
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id ;

    @Column(name="token_hash" , nullable = false , unique = true , length = 255)
    private String tokenHash ;

    @ManyToOne
    @JoinColumn(name="user_id" , nullable=false)
    private User user ;

    @ManyToOne
    @JoinColumn(name = "tenant_id" , nullable = false)
    private Tenant tenant ;

    @Column(name = "family_id" , nullable = false , length = 64)
    private String familyId ;

    @ManyToOne
    @JoinColumn(name = "parent_id")
    private RefreshToken parent ;

    @Column(nullable = false)
    private boolean used = false ;

    @Column(nullable = false)
    private boolean revoked = false;

    @Column(name = "revoked_at")
    private LocalDateTime revokedAt ;

    @Column(name = "created_at" , nullable = false)
    private LocalDateTime createdAt ;

    @Column(name ="revoked_reason" , length = 255)
    private String revokedReason ;

    @Column(name = "expires_at" , nullable = false)
    private LocalDateTime expiresAt ;

    @Column(name = "used_at")
    private LocalDateTime usedAt;

    @Column(name = "user_agent" , length = 500)
    private String userAgent ;

    @Column(name = "ip_address" , length = 45)
    private String ipAddress ;

    @Column(name = "os_name" , length = 50)
    private String osName ;

    @Column(name="device_type" , length = 30)
    private String deviceType;

    @Column(name = "last_used_at")
    private LocalDateTime lastUsedAt ;

    @Column(name = "browser_name" , length = 50)
    private String browserName ;

    public String getBrowserName() {
        return browserName;
    }

    public void setBrowserName(String browserName) {
        this.browserName = browserName;
    }

    public boolean isExpired()
    {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    public boolean isValid()
    {
        return !used && !revoked && !isExpired();
    }

    public void markUsed()
    {
        this.used = true ;
        this.usedAt = LocalDateTime.now();
    }

    public void revoke(String reason)
    {
        this.revoked = true;
        this.revokedAt = LocalDateTime.now();
        this.revokedReason = reason ;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public void setTokenHash(String tokenHash) {
        this.tokenHash = tokenHash;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Tenant getTenant() {
        return tenant;
    }

    public void setTenant(Tenant tenant) {
        this.tenant = tenant;
    }

    public String getFamilyId() {
        return familyId;
    }

    public void setFamilyId(String familyId) {
        this.familyId = familyId;
    }

    public RefreshToken getParent() {
        return parent;
    }

    public void setParent(RefreshToken parent) {
        this.parent = parent;
    }

    public boolean isUsed() {
        return used;
    }

    public void setUsed(boolean used) {
        this.used = used;
    }

    public boolean isRevoked() {
        return revoked;
    }

    public void setRevoked(boolean revoked) {
        this.revoked = revoked;
    }

    public LocalDateTime getRevokedAt() {
        return revokedAt;
    }

    public void setRevokedAt(LocalDateTime revokedAt) {
        this.revokedAt = revokedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getRevokedReason() {
        return revokedReason;
    }

    public void setRevokedReason(String revokedReason) {
        this.revokedReason = revokedReason;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public LocalDateTime getUsedAt() {
        return usedAt;
    }

    public void setUsedAt(LocalDateTime usedAt) {
        this.usedAt = usedAt;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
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

    public LocalDateTime getLastUsedAt() {
        return lastUsedAt;
    }

    public void setLastUsedAt(LocalDateTime lastUsedAt) {
        this.lastUsedAt = lastUsedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        RefreshToken that = (RefreshToken) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
