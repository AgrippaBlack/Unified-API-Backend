package com.example.UnifiedAPI.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.UnifiedAPI.entity.ConnectorDefinition;

@Repository
public interface ConnectorDefinitionRepository extends JpaRepository<ConnectorDefinition, Long>{
	
	List<ConnectorDefinition> findBySource(String source);
	List<ConnectorDefinition> findByIsPublicTrueOrTenantId(Long tenantId);
	Optional<ConnectorDefinition> findBySlug(String slug);

}
