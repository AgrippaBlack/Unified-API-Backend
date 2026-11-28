package com.example.UnifiedAPI.repository;

import com.example.UnifiedAPI.entity.Pipeline;
import com.example.UnifiedAPI.entity.Tenant;
import com.example.UnifiedAPI.util.PipelineStatus;
import com.example.UnifiedAPI.util.SyncMode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

@Repository
public interface PipelineRepository extends JpaRepository<Pipeline , Long> {

    List<Pipeline> findByTenantId(Long tenantId);

    Optional<Pipeline> findByIdAndTenantId(Long id , Long tenantId);

    List<Pipeline> findByConnectionId(Long connectionId);

    List<Pipeline> findByTenantIdAndStatus(Long tenantId , PipelineStatus status);

    Page<Pipeline> findByTenantId(Long tenantId , Pageable pageable);

    List<Pipeline> findBySyncModeAndStatusAndCronExpressionsIsNotNull(SyncMode syncMode,PipelineStatus status);

}
