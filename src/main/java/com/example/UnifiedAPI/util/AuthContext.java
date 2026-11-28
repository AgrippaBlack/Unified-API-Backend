package com.example.UnifiedAPI.util;

import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class AuthContext {

	private final HttpServletRequest request ;

	public AuthContext(HttpServletRequest request) {
		super();
		this.request = request;
	}
	
	public Long getUserId()
	{
		return (Long)request.getAttribute("userId");
	}
	
	public Long getTenantId()
	{
		return (Long)request.getAttribute("tenantId");
	}
	
	public String getEmail()
	{
		return request.getAttribute("email").toString();
	}
	
	public String getRole()
	{
		return request.getAttribute("role").toString();
	}
	
}
