package com.example.UnifiedAPI.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthResponse {

	private String token;
	private String email;
	private String role;
	private String tenantName ;
	private String refreshToken ;
	private String challengeToken ;
	private Boolean mfaRequired;
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getRole() {
		return role;
	}
	public void setRole(String role) {
		this.role = role;
	}
	public String getTenantName() {
		return tenantName;
	}
	public void setTenantName(String tenantName) {
		this.tenantName = tenantName;
	}

	public String getChallengeToken() {
		return challengeToken;
	}

	public void setChallengeToken(String challengeToken) {
		this.challengeToken = challengeToken;
	}

	public Boolean getMfaRequired() {
		return mfaRequired;
	}

	public void setMfaRequired(Boolean mfaRequired) {
		this.mfaRequired = mfaRequired;
	}

	public String getRefreshToken() {
		return refreshToken;
	}

	public void setRefreshToken(String refreshToken) {
		this.refreshToken = refreshToken;
	}

	public AuthResponse(String token, String email, String role, String tenantName , String refreshToken) {
		super();
		this.token = token;
		this.email = email;
		this.role = role;
		this.tenantName = tenantName;
		this.refreshToken = refreshToken ;
	}

	public AuthResponse(boolean mfaRequired, String challengeToken) {
		this.mfaRequired = mfaRequired;
		this.challengeToken = challengeToken;
	}

	public AuthResponse() {
	}
}
