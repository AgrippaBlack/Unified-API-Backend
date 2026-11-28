package com.example.UnifiedAPI.repository;

import java.util.List;
import java.util.Optional;

import com.example.UnifiedAPI.util.ConnectionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.UnifiedAPI.entity.Connection;
import com.example.UnifiedAPI.entity.ConnectorDefinition;

@Repository
public interface ConnectionRepository extends JpaRepository<Connection, Long>{

	Page<Connection> findByTenantId(Long tenantId, Pageable pageable);

	List<Connection> findByTenantId(Long tenantId);

	Optional<Connection> findByTenantIdAndConnectorDefinitionId(Long tenantId , Long connectorDefinitionId);

	boolean existsByTenantIdAndConnectorDefinitionIdAndStatus(Long tenantId , Long connectorDefinitionId , ConnectionStatus status);

	Optional<Connection> findByTenantIdAndId(Long tenantId , Long id);
	
}
