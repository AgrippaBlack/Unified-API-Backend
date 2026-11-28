package com.example.UnifiedAPI.service;

import com.example.UnifiedAPI.dto.PipelineRequest;
import com.example.UnifiedAPI.dto.PipelineResponse;
import com.example.UnifiedAPI.entity.*;
import com.example.UnifiedAPI.exception.InvalidOperationException;
import com.example.UnifiedAPI.exception.ResourceNotFoundException;
import com.example.UnifiedAPI.exception.ValidationException;
import com.example.UnifiedAPI.repository.*;
import com.example.UnifiedAPI.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PipelineServiceTest {

    @Mock
    private PipelineRepository pipelineRepository;

    @Mock
    private PipelineSchemaRepository pipelineSchemaRepository;

    @Mock
    private ConnectionRepository connectionRepository;

    @Mock
    private TargetEndpointRepository targetEndpointService;

    @Mock
    private TenantRepository tenantRepository;

    @Mock
    private AuthContext authContext;

    @InjectMocks
    private PipelineService pipelineService;

    private Tenant fakeTenant;

    private Connection fakeConnection ;

    private ConnectorDefinition fakeConnectorDefinition;

    private TargetEndpoint fakeTarget;

    private Pipeline fakePipeline ;

    @BeforeEach
    void setUp()
    {
        fakeTenant = new Tenant();
        fakeTenant.setId(1L);
        fakeTenant.setName("Acme Corp");

        fakeConnectorDefinition = new ConnectorDefinition();
        fakeConnectorDefinition.setId(2L);
        fakeConnectorDefinition.setName("Amazon Seller Central");

        fakeConnection = new Connection();
        fakeConnection.setId(5L);
        fakeConnection.setConnectorDefinition(fakeConnectorDefinition);

        fakeTarget = new TargetEndpoint();
        fakeTarget.setId(3L);
        fakeTarget.setName("My ERP System");

        fakePipeline = new Pipeline();
        fakePipeline.setId(1L);
        fakePipeline.setName("Amazon Orders to ERP");
        fakePipeline.setTenant(fakeTenant);
        fakePipeline.setConnection(fakeConnection);
        fakePipeline.setTargetEndpoint(fakeTarget);
        fakePipeline.setEntityType(EntityType.ORDERS);
        fakePipeline.setSyncMode(SyncMode.SCHEDULED);
        fakePipeline.setScheduleHours(6);
        fakePipeline.setStatus(PipelineStatus.DRAFT);
    }

    @Test
    void create_shouldReturnDraftPipeline_whenValidRequest()
    {
        PipelineRequest request = new PipelineRequest();
        request.setConnectionId(5L);
        request.setName("Amazon Orders to ERP");
        request.setEntityType("ORDERS");
        request.setSyncMode("SCHEDULED");
        request.setScheduleHours(6);

        when(authContext.getTenantId()).thenReturn(1L);
        when(connectionRepository.findByTenantIdAndId(1L , 5L))
                .thenReturn(Optional.of(fakeConnection));
        when(tenantRepository.findById(1L)).thenReturn(Optional.of(fakeTenant));
        when(pipelineRepository.save(any(Pipeline.class))).thenReturn(fakePipeline);

        PipelineResponse response = pipelineService.create(request);

        assertEquals("Amazon Orders to ERP",response.getName());
        assertEquals("DRAFT",response.getStatus());
        assertEquals("ORDERS",response.getEntityType());
        assertEquals(5L , response.getConnectionId());
        assertEquals("Amazon Seller Central",response.getConnectionName());

        verify(pipelineRepository, times(1)).save(any(Pipeline.class));


    }

    @Test
    void create_shouldThrowException_whenConnectionNotFound()
    {
        PipelineRequest request = new PipelineRequest();
        request.setName("Test Pipeline");
        request.setConnectionId(999L);
        request.setEntityType("ORDERS");
        request.setSyncMode("MANUAL");

        when(authContext.getTenantId()).thenReturn(1L);
        when(connectionRepository.findByTenantIdAndId(1L , 999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,()->{
            pipelineService.create(request);
        });

        verify(pipelineRepository,never()).save(any());
    }

    @Test
    void create_shouldThrowException_whenScheduledModeWithoutHours()
    {
        PipelineRequest request = new PipelineRequest();
        request.setName("Test Pipeline");
        request.setConnectionId(5L);
        request.setEntityType("ORDERS");
        request.setSyncMode("SCHEDULED");
        request.setScheduleHours(null);

        when(authContext.getTenantId()).thenReturn(1L);
        when(connectionRepository.findByTenantIdAndId(1L,5L)).thenReturn(Optional.of(fakeConnection));
        when(tenantRepository.findById(1L)).thenReturn(Optional.of(fakeTenant));
        assertThrows(ValidationException.class,()->{
            pipelineService.create(request);
        });

    }

    @Test
    void create_shouldThrowException_whenInvalidEntityType()
    {
        PipelineRequest request = new PipelineRequest();
        request.setName("Test Pipeline");
        request.setConnectionId(5L);
        request.setEntityType("MANUAL");

        when(authContext.getTenantId()).thenReturn(1L);
        when(connectionRepository.findByTenantIdAndId(1L,5L))
                .thenReturn(Optional.of(fakeConnection));
        when(tenantRepository.findById(1L))
                .thenReturn(Optional.of(fakeTenant));

        assertThrows(ValidationException.class,()->{
            pipelineService.create(request);
        });
    }

    @Test
    void getById_shouldReturnPipeline_whenExists()
    {
        when(authContext.getTenantId()).thenReturn(1L);
        when(pipelineRepository.findByIdAndTenantId(1L,1L))
                .thenReturn(Optional.of(fakePipeline));

        PipelineResponse response = pipelineService.getById(1L);
        assertEquals("Amazon Orders to ERP",response.getName());
        assertEquals(1L,response.getId());
        assertEquals("Amazon Seller Central" , response.getConnectionName());

    }

    @Test
    void getById_shouldThrowException_whenNotFound()
    {
        when(authContext.getTenantId()).thenReturn(1L);
        when(pipelineRepository.findByIdAndTenantId(999L , 1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class , ()->{
            pipelineService.getById(999L);
        });
    }

    @Test
    void toggle_shouldPause_whenActive()
    {
        fakePipeline.setStatus(PipelineStatus.ACTIVE);
        when(authContext.getTenantId()).thenReturn(1L);
        when(pipelineRepository.findByIdAndTenantId(1L,1L)).thenReturn(Optional.of(fakePipeline));
        when(pipelineRepository.save(any(Pipeline.class))).thenReturn(fakePipeline);

        PipelineResponse response = pipelineService.toggle(1L);

        assertEquals("PAUSED",response.getStatus());

        verify(pipelineRepository,times(1)).save(any(Pipeline.class));
    }

    @Test
    void toggle_shouldActivate_whenPaused() {
        fakePipeline.setStatus(PipelineStatus.PAUSED);

        when(authContext.getTenantId()).thenReturn(1L);
        when(pipelineRepository.findByIdAndTenantId(1L, 1L))
                .thenReturn(Optional.of(fakePipeline));
        when(pipelineRepository.save(any(Pipeline.class)))
                .thenReturn(fakePipeline);

        PipelineResponse response = pipelineService.toggle(1L);

        assertEquals("ACTIVE", response.getStatus());
    }

    @Test
    void toggle_shouldThrowException_whenDraft() {
        fakePipeline.setStatus(PipelineStatus.DRAFT);

        when(authContext.getTenantId()).thenReturn(1L);
        when(pipelineRepository.findByIdAndTenantId(1L, 1L))
                .thenReturn(Optional.of(fakePipeline));

        assertThrows(InvalidOperationException.class, () -> {
            pipelineService.toggle(1L);
        });
    }

    // ─── Activate Tests ────────────────────────────────

    @Test
    void activate_shouldThrowException_whenAlreadyActive() {
        fakePipeline.setStatus(PipelineStatus.ACTIVE);

        when(authContext.getTenantId()).thenReturn(1L);
        when(pipelineRepository.findByIdAndTenantId(1L, 1L))
                .thenReturn(Optional.of(fakePipeline));

        assertThrows(InvalidOperationException.class, () -> {
            pipelineService.activate(1L);
        });
    }

    @Test
    void activate_shouldThrowException_whenNoTarget() {
        fakePipeline.setStatus(PipelineStatus.DRAFT);
        fakePipeline.setTargetEndpoint(null);

        when(authContext.getTenantId()).thenReturn(1L);
        when(pipelineRepository.findByIdAndTenantId(1L, 1L))
                .thenReturn(Optional.of(fakePipeline));

        assertThrows(InvalidOperationException.class, () -> {
            pipelineService.activate(1L);
        });
    }

    @Test
    void activate_shouldThrowException_whenNoSourceSchema() {
        fakePipeline.setStatus(PipelineStatus.DRAFT);

        PipelineSchema targetSchema = new PipelineSchema();
        targetSchema.setSide(SchemaSide.TARGET);

        when(authContext.getTenantId()).thenReturn(1L);
        when(pipelineRepository.findByIdAndTenantId(1L, 1L))
                .thenReturn(Optional.of(fakePipeline));
        when(pipelineSchemaRepository.findByPipelineId(1L))
                .thenReturn(List.of(targetSchema));

        assertThrows(InvalidOperationException.class, () -> {
            pipelineService.activate(1L);
        });
    }

    @Test
    void activate_shouldSucceed_whenAllConditionsMet() {
        fakePipeline.setStatus(PipelineStatus.DRAFT);

        PipelineSchema sourceSchema = new PipelineSchema();
        sourceSchema.setSide(SchemaSide.SOURCE);
        PipelineSchema targetSchema = new PipelineSchema();
        targetSchema.setSide(SchemaSide.TARGET);

        when(authContext.getTenantId()).thenReturn(1L);
        when(pipelineRepository.findByIdAndTenantId(1L, 1L))
                .thenReturn(Optional.of(fakePipeline));
        when(pipelineSchemaRepository.findByPipelineId(1L))
                .thenReturn(List.of(sourceSchema, targetSchema));
        when(pipelineRepository.save(any(Pipeline.class)))
                .thenReturn(fakePipeline);

        PipelineResponse response = pipelineService.activate(1L);

        assertEquals("ACTIVE", response.getStatus());
        verify(pipelineRepository, times(1)).save(any(Pipeline.class));
    }

    // ─── Delete Tests ──────────────────────────────────

    @Test
    void delete_shouldArchivePipeline() {
        when(authContext.getTenantId()).thenReturn(1L);
        when(pipelineRepository.findByIdAndTenantId(1L, 1L))
                .thenReturn(Optional.of(fakePipeline));

        pipelineService.delete(1L);

        assertEquals(PipelineStatus.ARCHIVED, fakePipeline.getStatus());
        verify(pipelineRepository, times(1)).save(fakePipeline);
    }

    @Test
    void delete_shouldThrowException_whenNotFound() {
        when(authContext.getTenantId()).thenReturn(1L);
        when(pipelineRepository.findByIdAndTenantId(999L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            pipelineService.delete(999L);
        });
    }
}
