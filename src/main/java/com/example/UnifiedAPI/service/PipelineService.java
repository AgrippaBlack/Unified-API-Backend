package com.example.UnifiedAPI.service;

import com.example.UnifiedAPI.dto.PipelineRequest;
import com.example.UnifiedAPI.dto.PipelineResponse;
import com.example.UnifiedAPI.entity.*;
import com.example.UnifiedAPI.exception.InvalidOperationException;
import com.example.UnifiedAPI.exception.ResourceNotFoundException;
import com.example.UnifiedAPI.exception.ValidationException;
import com.example.UnifiedAPI.repository.*;
import com.example.UnifiedAPI.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PipelineService {

    private final PipelineRepository pipelineRepository;
    private final ConnectionRepository connectionRepository;
    private final TenantRepository tenantRepository;
    private final AuthContext authContext;
    private final PipelineSchemaRepository pipelineSchemaRepository;
    private final TargetEndpointRepository targetEndpointRepository;

    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBER')")
    public PipelineResponse create(PipelineRequest request)
    {
        Long tenantId = authContext.getTenantId();

        Connection connection = connectionRepository.findByTenantIdAndId(tenantId,request.getConnectionId()).orElseThrow(()->new ResourceNotFoundException("Connection not found"));

        Tenant tenant = tenantRepository.findById(tenantId).orElseThrow(()->new ResourceNotFoundException("Tenant not found"));

        EntityType entityType = parseEntity(request.getEntityType());

        SyncMode syncMode = parseSyncMode(request.getSyncMode());

        validateSyncMode(syncMode , request);

        Pipeline pipeline = new Pipeline();
        pipeline.setTenant(tenant);
        pipeline.setName(request.getName());
        pipeline.setConnection(connection);
        pipeline.setEntityType(entityType);
        pipeline.setFilters(request.getFilters());
        pipeline.setSyncMode(syncMode);
        if(request.getTargetEndpointId()!=null)
        {
            TargetEndpoint target = targetEndpointRepository.findByTenantIdAndId(tenantId,request.getTargetEndpointId()).orElseThrow(()->new ResourceNotFoundException("This Target Endpoint was not configured by Tenant"));
            pipeline.setTargetEndpoint(target);
        }
        pipeline.setStatus(PipelineStatus.DRAFT);
        applySyncModeFields(pipeline,syncMode , request);
        pipelineRepository.save(pipeline);
        return buildResponse(pipeline);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBER', 'VIEWER')")
    public Page<PipelineResponse> getAll(Pageable pageable)
    {
        Long tenantId = authContext.getTenantId();
        return pipelineRepository.findByTenantId(tenantId , pageable)
                .map(this::buildResponse);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBER', 'VIEWER')")
    public PipelineResponse getById(Long id)
    {
        Long tenantId = authContext.getTenantId();
        Pipeline pipeline = pipelineRepository.findByIdAndTenantId(id,tenantId).orElseThrow(()->new ResourceNotFoundException("Pipeline Not found"));
        return buildResponse(pipeline);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBER')")
    public PipelineResponse update(Long id , PipelineRequest request)
    {
        Long tenantId = authContext.getTenantId();

        Pipeline pipeline = pipelineRepository.findByIdAndTenantId(id,tenantId).orElseThrow(()->new ResourceNotFoundException("Pipeline Not found"));

        if(!pipeline.getConnection().getId().equals(request.getConnectionId()))
        {
            Connection newConnection = connectionRepository.findByTenantIdAndId(tenantId , request.getConnectionId())
                    .orElseThrow(()->new ResourceNotFoundException("Client has not connected with this Connector"));
            pipeline.setConnection(newConnection);
        }

        if(request.getTargetEndpointId()!=null)
        {
            Long currentTargetId = pipeline.getTargetEndpoint()!=null?pipeline.getTargetEndpoint().getId():null;

            if(!request.getTargetEndpointId().equals(currentTargetId))
            {
                TargetEndpoint newTarget = targetEndpointRepository.findByTenantIdAndId(tenantId,request.getTargetEndpointId()).orElseThrow(()->new ResourceNotFoundException("New Target is not Subscribed yet , Subscribe it and Try again Please"));
                pipeline.setTargetEndpoint(newTarget);
            }
        }

        EntityType entityType = parseEntity(request.getEntityType());
        SyncMode syncMode = parseSyncMode(request.getSyncMode());

        pipeline.setName(request.getName());
        pipeline.setEntityType(entityType);
        pipeline.setSyncMode(syncMode);
        pipeline.setFilters(request.getFilters());

        applySyncModeFields(pipeline,syncMode,request);
        pipelineRepository.save(pipeline);
        return buildResponse(pipeline);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long id)
    {
        Long tenantId = authContext.getTenantId();
        Pipeline pipeline = pipelineRepository.findByIdAndTenantId(id , tenantId)
                .orElseThrow(()->new ResourceNotFoundException("No Pipeline found with this Tenant ID "));
        pipeline.setStatus(PipelineStatus.ARCHIVED);
        pipelineRepository.save(pipeline);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBER')")
    public PipelineResponse toggle(Long id)
    {
        Long tenantId = authContext.getTenantId();

        Pipeline pipeline = pipelineRepository.findByIdAndTenantId(id , tenantId).orElseThrow(()->new ResourceNotFoundException("Pipeline assocaited with this Account not found"));

        if(pipeline.getStatus()==PipelineStatus.ACTIVE)
        {
            pipeline.setStatus(PipelineStatus.PAUSED);
        }
        else if(pipeline.getStatus()==PipelineStatus.PAUSED)
        {
            pipeline.setStatus(PipelineStatus.ACTIVE);
        }
        else {
            throw new InvalidOperationException(
                    "Can only toggle ACTIVE or PAUSED pipelines. Current status: " + pipeline.getStatus());
        }

        pipelineRepository.save(pipeline);

        return buildResponse(pipeline);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBER')")
    public PipelineResponse activate(Long id)
    {
        Long tenantId = authContext.getTenantId();

        Pipeline pipeline = pipelineRepository.findByIdAndTenantId(id,tenantId).orElseThrow(()->new ResourceNotFoundException("Pipeline Not found for this tenant"));

        if(pipeline.getStatus()!=PipelineStatus.DRAFT&&pipeline.getStatus()!=PipelineStatus.ERROR)
        {
            throw new InvalidOperationException("Can only Activate in Draft or Error Pipeline . Current Status : " + pipeline.getStatus());
        }

        if(pipeline.getTargetEndpoint()==null)
        {
            throw new InvalidOperationException("Target Endpoint should be configured before Activating it");
        }

        List<PipelineSchema> schemas = pipelineSchemaRepository.findByPipelineId(id);

        boolean hasSource = schemas.stream()
                        .anyMatch(schema->schema.getSide()== SchemaSide.SOURCE);

        boolean hasTarget = schemas.stream()
                .anyMatch(schema->schema.getSide()== SchemaSide.TARGET);

        if(!hasTarget)
        {
            throw new InvalidOperationException("Upload Target Schema before Activating");
        }

        if(!hasSource)
        {
            throw new InvalidOperationException("Upload Source Schema before Activating");
        }

        pipeline.setStatus(PipelineStatus.ACTIVE);
        pipelineRepository.save(pipeline);

        return buildResponse(pipeline);
    }

    private void validateSyncMode(SyncMode syncMode , PipelineRequest request)
    {
        if(syncMode==SyncMode.SCHEDULED)
        {
            if(request.getScheduleHours()==null||request.getScheduleHours()<=0)
            {
                throw new ValidationException("Schedule hours must be greater than 0 for SCHEDILED mode");
            }
        }
        else if(syncMode==SyncMode.CRON){
            if(request.getCronExpression()==null||request.getCronExpression().isBlank())
            {
                throw new ValidationException("Cron expression is required for CRON MOde ");
            }
        }
    }

    private void applySyncModeFields(Pipeline pipeline , SyncMode syncMode , PipelineRequest request)
    {
        if(syncMode==SyncMode.SCHEDULED)
        {
            pipeline.setScheduleHours(request.getScheduleHours());
            pipeline.setCronExpressions(null);
        }
        else if(syncMode==SyncMode.CRON)
        {
            pipeline.setCronExpressions(request.getCronExpression());
            pipeline.setScheduleHours(null);
        }
        else {
            pipeline.setScheduleHours(null);
            pipeline.setCronExpressions(null);
        }
    }

    private EntityType parseEntity(String entityType)
    {
        try {
            return EntityType.valueOf(entityType.toUpperCase());
        } catch (IllegalArgumentException e)
        {
            throw new ValidationException("Invalid entity type : "+entityType);
        }
    }

    private SyncMode parseSyncMode(String syncMode)
    {
        try {
            return SyncMode.valueOf(syncMode.toUpperCase());
        } catch(IllegalArgumentException e)
        {
            throw new ValidationException("Invalid Sync Mode : "+syncMode);
        }
    }

    private PipelineResponse buildResponse(Pipeline pipeline)
    {
        String connectionName = pipeline.getConnection().getConnectorDefinition().getName();

        Long targetId = null;
        String targetName = null;
        if(!(pipeline.getTargetEndpoint()==null))
        {
            targetId = pipeline.getTargetEndpoint().getId();
            targetName = pipeline.getTargetEndpoint().getName();
        }

        return new PipelineResponse(
                pipeline.getId(),
                pipeline.getName(),
                pipeline.getConnection().getId(),
                connectionName,
                pipeline.getEntityType().toString(),
                pipeline.getFilters(),
                pipeline.getSyncMode().toString(),
                pipeline.getScheduleHours(),
                pipeline.getCronExpressions(),
                pipeline.getLastSyncedAt()!=null?pipeline.getLastSyncedAt().toString():null,
                pipeline.getNextRunAt()!=null?pipeline.getNextRunAt().toString():null,
                pipeline.getStatus().toString(),
                pipeline.getCurrentVersion(),
                pipeline.getCreatedAt()!=null?pipeline.getCreatedAt().toString():null,
                pipeline.getUpdatedAt()!=null?pipeline.getUpdatedAt().toString():null,
                targetId,
                targetName

        );
    }

}
