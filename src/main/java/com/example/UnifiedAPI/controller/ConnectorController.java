package com.example.UnifiedAPI.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.UnifiedAPI.dto.ConnectorResponse;
import com.example.UnifiedAPI.service.ConnectorService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/connectors")
public class ConnectorController {

	private final ConnectorService connectorService;

	public ConnectorController(ConnectorService connectorService) {
		super();
		this.connectorService = connectorService;
	}
	
	@GetMapping
	public ResponseEntity<List<ConnectorResponse>> getAllConnectors()
	{
		return ResponseEntity.ok(connectorService.getAllConnectors());
	}
	
	@GetMapping("/{slug}")
	public ResponseEntity<ConnectorResponse> getConnector(@PathVariable String slug)
	{
		return ResponseEntity.ok(connectorService.getConnectorBySlug(slug));
	}
	
}
