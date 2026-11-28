package com.example.UnifiedAPI.repository;

import com.example.UnifiedAPI.entity.SyncRun;
import com.example.UnifiedAPI.util.SyncRunStatus;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SyncRunRepository extends JpaRepository<SyncRun , Long>
{
    Page<SyncRun> findByPipelineIdAndPipelineTenantIdOrderByStartedAtDesc(Long pipelineId , Long tenantId , Pageable pageable);
    Page<SyncRun> findByPipelineTenantIdOrderByStartedAtDesc(Long tenantId , Pageable pageable);
    Page<SyncRun> findByPipelineTenantIdAndStatusOrderByStartedAtDesc(Long tenantId , SyncRunStatus status , Pageable pageable);
    Optional<SyncRun> findByIdAndPipelineTenantId(Long syncRunId , Long tenantId);
    List<SyncRun> findByStatus(SyncRunStatus status);
    Optional<SyncRun> findFirstByPipelineIdAndStatusIn(Long pipelineId , Collection<SyncRunStatus> statuses);

}