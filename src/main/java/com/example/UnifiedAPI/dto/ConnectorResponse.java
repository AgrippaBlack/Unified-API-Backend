package com.example.UnifiedAPI.dto;

import lombok.Data;

@Data
public class ConnectorResponse {

	private Long id ;
	private String name ;
	private String slug ;
	private String category ;
	private String description ;
	private String authType;
	private String logoUrl;
	private String source;
	private boolean isPublic ;
	
	private boolean isConnected ;

	private Long connectionId ;
	
	private String connectedAt;

	public ConnectorResponse(Long id, String name, String slug, String category, String description, String authType,
			String logoUrl, String source, boolean isPublic, boolean isConnected, Long connectionId , String connectedAt) {
		super();
		this.id = id;
		this.name = name;
		this.slug = slug;
		this.category = category;
		this.description = description;
		this.authType = authType;
		this.logoUrl = logoUrl;
		this.source = source;
		this.isPublic = isPublic;
		this.isConnected = isConnected;
		this.connectionId=connectionId;
		this.connectedAt = connectedAt;
	}
	
	
	
}
