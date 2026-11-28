package com.example.UnifiedAPI.entity;

import java.time.LocalDateTime;
import java.util.Objects;

import com.example.UnifiedAPI.util.ConnectionStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name="connections")
public class Connection {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;
	
	@ManyToOne
	@JoinColumn(name="tenant_id",nullable=false)
	private Tenant tenant ;
	
	@ManyToOne
	@JoinColumn(name="connector_definition_id" , nullable = false)
	private ConnectorDefinition connectorDefinition ;
	
	@Column(columnDefinition="TEXT")
	private String refreshToken;
	
	private LocalDateTime tokenExpiresAt;
	
	@CreationTimestamp
	private LocalDateTime connectedAt;

	@Enumerated(EnumType.STRING)
	@Column(nullable=false , columnDefinition = "VARCHAR(50)")
	private ConnectionStatus status;

   @Column(columnDefinition = "TEXT")
   private String accessToken;

	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Tenant getTenant() {
		return tenant;
	}

	public void setTenant(Tenant tenant) {
		this.tenant = tenant;
	}

	public ConnectorDefinition getConnectorDefinition() {
		return connectorDefinition;
	}

	public void setConnectorDefinition(ConnectorDefinition connectorDefinition) {
		this.connectorDefinition = connectorDefinition;
	}

	public String getRefreshToken() {
		return refreshToken;
	}

	public void setRefreshToken(String refreshToken) {
		this.refreshToken = refreshToken;
	}

	public LocalDateTime getTokenExpiresAt() {
		return tokenExpiresAt;
	}

	public void setTokenExpiresAt(LocalDateTime tokenExpiresAt) {
		this.tokenExpiresAt = tokenExpiresAt;
	}

	public ConnectionStatus getStatus() {
		return status;
	}

	public void setStatus(ConnectionStatus status) {
		this.status = status;
	}

	public LocalDateTime getConnectedAt() {
		return connectedAt;
	}

	public void setConnectedAt(LocalDateTime connectedAt) {
		this.connectedAt = connectedAt;
	}

	@Override
	public String toString() {
		return "Connection [id=" + id + ", tenant=" + tenant + ", connectorDefinition=" + connectorDefinition
				+ ", refreshToken=" + refreshToken + ", tokenExpiresAt=" + tokenExpiresAt + ", status=" + status
				+ ", connectedAt=" + connectedAt + "]";
	}

	@Override
	public int hashCode() {
		return Objects.hash(connectedAt, connectorDefinition, id, refreshToken, status, tenant, tokenExpiresAt);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Connection other = (Connection) obj;
		return Objects.equals(connectedAt, other.connectedAt)
				&& Objects.equals(connectorDefinition, other.connectorDefinition) && Objects.equals(id, other.id)
				&& Objects.equals(refreshToken, other.refreshToken) && Objects.equals(status, other.status)
				&& Objects.equals(tenant, other.tenant) && Objects.equals(tokenExpiresAt, other.tokenExpiresAt);
	}
	
	
	
	
}
