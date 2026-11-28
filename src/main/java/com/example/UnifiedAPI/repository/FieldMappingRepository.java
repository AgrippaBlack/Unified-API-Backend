package com.example.UnifiedAPI.repository;

import com.example.UnifiedAPI.entity.FieldMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FieldMappingRepository extends JpaRepository<FieldMapping,Long> {

Optional<FieldMapping> findByPipelineIdAndPipelineTenantId(Long id, Long TenantId);

}
