package com.example.UnifiedAPI.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.example.UnifiedAPI.exception.ResourceNotFoundException;
import com.example.UnifiedAPI.util.ConnectionStatus;
import org.springframework.stereotype.Service;

import com.example.UnifiedAPI.dto.ConnectorResponse;
import com.example.UnifiedAPI.entity.Connection;
import com.example.UnifiedAPI.entity.ConnectorDefinition;
import com.example.UnifiedAPI.repository.ConnectionRepository;
import com.example.UnifiedAPI.repository.ConnectorDefinitionRepository;
import com.example.UnifiedAPI.util.AuthContext;

@Service
public class ConnectorService {

	private final ConnectorDefinitionRepository conndefRepo ;
	private final ConnectionRepository connRepo ;
	private final AuthContext authContext;
	public ConnectorService(ConnectorDefinitionRepository conndefRepo, ConnectionRepository connRepo,
			AuthContext authContext) {
		super();
		this.conndefRepo = conndefRepo;
		this.connRepo = connRepo;
		this.authContext = authContext;
	}
	
	public List<ConnectorResponse> getAllConnectors()
	{
		Long tenantId = authContext.getTenantId();
		
		List<ConnectorDefinition> connectors = conndefRepo.findByIsPublicTrueOrTenantId(tenantId);
		
		List<Connection> connections = connRepo.findByTenantId(tenantId);
		
		return connectors.stream().map(connector->
		{
			Optional<Connection> connection = connections.stream().filter(c->c.getConnectorDefinition().getId().equals(connector.getId())&&c.getStatus().equals(ConnectionStatus.ACTIVE)).findFirst();
			return new ConnectorResponse(
					connector.getId(),
				    connector.getName(),
				    connector.getSlug(),
				    connector.getCategory(),
				    connector.getDescription(),
				    connector.getAuthType().toString(),
				    connector.getLogoUrl(),
				    connector.getSource(),
				    connector.isPublic(),
				    connection.isPresent(),
					connection.map(Connection::getId).orElse(null),
				    connection.map(c->c.getConnectedAt().toString()).orElse(null));
					
		}
				).collect(Collectors.toList());
	}
	
	public ConnectorResponse getConnectorBySlug(String slug)
	{
		Long tenantId = authContext.getTenantId();
		
		ConnectorDefinition connector = conndefRepo.findBySlug(slug).orElseThrow(()->new ResourceNotFoundException("Connector not found"));
		
		Optional<Connection> connection = connRepo.findByTenantIdAndConnectorDefinitionId(tenantId,connector.getId());
		
		boolean isConnected = connection.map(c->c.getStatus().equals(ConnectionStatus.ACTIVE)).orElse(false);
		
		return new ConnectorResponse(
				connector.getId(),
				connector.getName(),
				connector.getSlug(),
				connector.getCategory(),
				connector.getDescription(),
				connector.getAuthType().toString(),
				connector.getLogoUrl(),
				connector.getSource(),
				connector.isPublic(),
				isConnected,
				connection.map(Connection::getId).orElse(null),
				connection.map(c->c.getConnectedAt().toString()).orElse(null)
				
				);
	}
	
}
