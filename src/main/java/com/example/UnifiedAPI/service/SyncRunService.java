package com.example.UnifiedAPI.service;

import com.example.UnifiedAPI.dto.SyncRunRecordResponse;
import com.example.UnifiedAPI.dto.SyncRunResponse;
import com.example.UnifiedAPI.entity.SyncRun;
import com.example.UnifiedAPI.entity.SyncRunRecord;
import com.example.UnifiedAPI.exception.InvalidOperationException;
import com.example.UnifiedAPI.exception.ResourceNotFoundException;
import com.example.UnifiedAPI.repository.PipelineRepository;
import com.example.UnifiedAPI.repository.SyncRunRecordRepository;
import com.example.UnifiedAPI.repository.SyncRunRepository;
import com.example.UnifiedAPI.util.AuthContext;
import com.example.UnifiedAPI.util.SyncRecordStage;
import com.example.UnifiedAPI.util.SyncRunStatus;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.LoggerFactoryFriend;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Console;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class SyncRunService {

    private final SyncRunRepository syncRunRepository;
    private final PipelineRepository pipelineRepository;
    private final AuthContext authContext;
    private final SyncRunRecordRepository syncRunRecordRepository;

    private static final Logger log = LoggerFactory.getLogger(SyncRunService.class);

    public Page<SyncRunRecordResponse> getRecords(Long syncRunId , SyncRecordStage stage , Pageable pageable)
    {
        Long tenantId = authContext.getTenantId();

        syncRunRepository.findByIdAndPipelineTenantId(syncRunId,tenantId).orElseThrow(()->new ResourceNotFoundException("SyncRun Not found with ID "));


        Page<SyncRunRecord> records = (stage==null) ? syncRunRecordRepository.findBySyncRunId(syncRunId,pageable)
                : syncRunRecordRepository.findBySyncRunIdAndStage(syncRunId , stage , pageable);

        return records.map(this::toRecordResponse);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBER', 'VIEWER')")
    public SyncRunResponse getById(Long syncRunId)
    {
        Long tenantId = authContext.getTenantId();

        SyncRun run = syncRunRepository.findByIdAndPipelineTenantId(syncRunId,tenantId)
                .orElseThrow(()->new ResourceNotFoundException("No Such Sync Run found"));

        return toResponse(run);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBER', 'VIEWER')")
    public Page<SyncRunResponse> findByIdAndTenantId(Long pipelineId , Pageable pageable)
    {
        Long tenantId = authContext.getTenantId();

        pipelineRepository.findByIdAndTenantId(pipelineId,tenantId).orElseThrow(()->new ResourceNotFoundException("No Such Pipeline found"));

        return syncRunRepository.findByPipelineIdAndPipelineTenantIdOrderByStartedAtDesc(pipelineId,tenantId,pageable).map(this::toResponse);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBER', 'VIEWER')")
    public Page<SyncRunResponse> findByTenantId(Pageable pageable)
    {
        Long tenantId = authContext.getTenantId();

        return syncRunRepository.findByPipelineTenantIdOrderByStartedAtDesc(tenantId,pageable).map(this::toResponse);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBER')")
    public SyncRunResponse cancel(Long syncRunId)
    {
        Long tenantId = authContext.getTenantId();

        SyncRun run = syncRunRepository.findByIdAndPipelineTenantId(syncRunId,tenantId).orElseThrow(()->new ResourceNotFoundException("No such Syncrun Found associated to this Tenant"));

        Set<SyncRunStatus> cancellable = Set.of(
                SyncRunStatus.PENDING,
                SyncRunStatus.FETCHING,
                SyncRunStatus.FORWARDING,
                SyncRunStatus.TRANSFORMING
        );

        if(!cancellable.contains(run.getStatus()))
        {
            throw new InvalidOperationException("The Sync is in status :"+run.getStatus()+" hence cannot be cancelled!! ");
        }

        run.setCancellationRequested(true);
        syncRunRepository.save(run);

        log.info("Cancellation requested for Sync Run : {}",syncRunId);

        return toResponse(run);
    }
    private SyncRunResponse toResponse(SyncRun run) {
        Long durationSeconds = null;
        if(run.getStartedAt()!=null&&run.getCompletedAt()!=null)
        {
            durationSeconds = ChronoUnit.SECONDS.between(run.getStartedAt(),run.getCompletedAt());
        }

        Map<String,Long> stageCounts = new HashMap<>();
        for(SyncRecordStage stage : SyncRecordStage.values())
        {
            long count = syncRunRecordRepository.countBySyncRunIdAndStage(run.getId(),stage);
            stageCounts.put(stage.name(),count);
        }

        return new SyncRunResponse(
                run.getId(),
                run.getPipeline().getId(),
                run.getPipeline().getName(),
                run.getStatus().name(),
                run.getStartedAt()!=null?run.getStartedAt().toString():null,
                run.getCompletedAt()!=null?run.getCompletedAt().toString():null,
                run.getRecordsFetched(),
                run.getRecordsDelivered(),
                run.getRecordsFailed(),
                run.getErrorMessage(),
                run.getMappingVersion(),
                durationSeconds,
                run.getLastCheckedAt()!=null?run.getLastCheckedAt().toString():null,
                stageCounts
        );
    }

    private SyncRunRecordResponse toRecordResponse(SyncRunRecord syncRunRecord)
    {
        return new SyncRunRecordResponse(
                syncRunRecord.getId(),
                syncRunRecord.getSyncRun().getId(),
                syncRunRecord.getStage().name(),
                syncRunRecord.getRawJson(),
                syncRunRecord.getTransformedJson(),
                syncRunRecord.getErrorMessage(),
                syncRunRecord.getCreatedAt(),
                syncRunRecord.getUpdatedAt()
        );
    }


}
