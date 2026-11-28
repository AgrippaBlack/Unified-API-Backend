package com.example.UnifiedAPI.entity;

import java.time.LocalDateTime;
import java.util.Objects;

import com.example.UnifiedAPI.util.AuthType;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name="connector_definitions")
public class ConnectorDefinition {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable=false)
	private String name;
	
	@Column(nullable=false , unique = true)
	private String slug;
	
	@Column(nullable=false)
	private String description ;

	@Enumerated(EnumType.STRING)
	@Column(nullable=false , columnDefinition = "VARCHAR(50)")
	private AuthType authType;
	
	private String logoUrl;
	
	@Column(nullable=false)
	private String source;
	
	@ManyToOne
	@JoinColumn(name="tenant_id")
	private Tenant tenant ;
	
	@Column(nullable=false)
	private boolean isPublic ;
	
	@Column
	private String category;
	
	@CreationTimestamp
	private LocalDateTime createdAt;

	private String authUrl;

	private String tokenUrl;

	private String clientId;

	@Column(columnDefinition = "TEXT")
	private String clientSecret;

	private String scopes;

	@Column(name="oauth_provider")
	private String oauthProvider;

	@Column(name = "api_adapter")
	private String apiAdapter;

	@Override
	public String toString() {
		return "ConnectorDefinition [id=" + id + ", name=" + name + ", slug=" + slug + ", description=" + description
				+ ", authType=" + authType + ", logoUrl=" + logoUrl + ", source=" + source + ", tenant=" + tenant
				+ ", isPublic=" + isPublic + ", createdAt=" + createdAt + "]";
	}

	public AuthType getAuthType() {
		return authType;
	}

	public void setAuthType(AuthType authType) {
		this.authType = authType;
	}

	public String getAuthUrl() {
		return authUrl;
	}

	public void setAuthUrl(String authUrl) {
		this.authUrl = authUrl;
	}

	public String getTokenUrl() {
		return tokenUrl;
	}

	public void setTokenUrl(String tokenUrl) {
		this.tokenUrl = tokenUrl;
	}

	public String getClientId() {
		return clientId;
	}

	public void setClientId(String clientId) {
		this.clientId = clientId;
	}

	public String getClientSecret() {
		return clientSecret;
	}

	public void setClientSecret(String clientSecret) {
		this.clientSecret = clientSecret;
	}

	public String getScopes() {
		return scopes;
	}

	public void setScopes(String scopes) {
		this.scopes = scopes;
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

	public String getSlug() {
		return slug;
	}

	public void setSlug(String slug) {
		this.slug = slug;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}


	public String getLogoUrl() {
		return logoUrl;
	}

	public void setLogoUrl(String logoUrl) {
		this.logoUrl = logoUrl;
	}

	public String getSource() {
		return source;
	}

	public void setSource(String source) {
		this.source = source;
	}

	public Tenant getTenant() {
		return tenant;
	}

	public void setTenant(Tenant tenant) {
		this.tenant = tenant;
	}

	public boolean isPublic() {
		return isPublic;
	}

	public void setPublic(boolean isPublic) {
		this.isPublic = isPublic;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	@Override
	public int hashCode() {
		return Objects.hash(authType, createdAt, description, id, isPublic, logoUrl, name, slug, source, tenant);
	}


	@Override
	public boolean equals(Object o) {
		if (o == null || getClass() != o.getClass()) return false;
		ConnectorDefinition that = (ConnectorDefinition) o;
		return Objects.equals(id, that.id);
	}

	public ConnectorDefinition(Long id, String name, String slug, String description, AuthType authType, String logoUrl,
	                           String source, Tenant tenant, boolean isPublic, LocalDateTime createdAt) {
		super();
		this.id = id;
		this.name = name;
		this.slug = slug;
		this.description = description;
		this.authType = authType;
		this.logoUrl = logoUrl;
		this.source = source;
		this.tenant = tenant;
		this.isPublic = isPublic;
		this.createdAt = createdAt;
	}

	public ConnectorDefinition() {
		super();
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}


	public String getOauthProvider() {
		return oauthProvider;
	}

	public String getApiAdapter() {
		return apiAdapter;
	}

	public void setApiAdapter(String apiAdapter) {
		this.apiAdapter = apiAdapter;
	}

	public void setOauthProvider(String oauthProvider) {
		this.oauthProvider = oauthProvider;
	}
}
