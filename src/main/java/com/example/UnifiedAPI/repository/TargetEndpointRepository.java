package com.example.UnifiedAPI.repository;

import com.example.UnifiedAPI.entity.TargetEndpoint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TargetEndpointRepository extends JpaRepository<TargetEndpoint , Long> {

   List<TargetEndpoint> findByTenantId(Long tenantId);

   Optional<TargetEndpoint> findByTenantIdAndId(Long tenantId , Long id);

   Optional<TargetEndpoint> findByTenantIdAndName(Long tenantId , String name);
   Page<TargetEndpoint> findByTenantId(Long tenantId , Pageable pageable);
}
