package com.example.UnifiedAPI.service;

import com.example.UnifiedAPI.dto.ConnectionResponse;
import com.example.UnifiedAPI.entity.Connection;
import com.example.UnifiedAPI.repository.ConnectionRepository;
import com.example.UnifiedAPI.util.AuthContext;
import io.swagger.v3.oas.annotations.servers.Server;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ConnectionService {

    private final ConnectionRepository connectionRepository;
    private final AuthContext authContext;

    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBER', 'VIEWER')")
    public Page<ConnectionResponse> listForTenant(Pageable pageable)
    {
        Long tenantId = authContext.getTenantId();
        return connectionRepository.findByTenantId(tenantId,pageable)
                .map(this::toResponse);
    }

    private ConnectionResponse toResponse(Connection c)
    {
        LocalDateTime expiresAt = c.getTokenExpiresAt();
        boolean expired = expiresAt!=null && expiresAt.isBefore(LocalDateTime.now());

        return new ConnectionResponse(
                c.getId(),
                c.getConnectorDefinition().getId(),
                c.getConnectorDefinition().getSlug(),
                c.getConnectorDefinition().getName(),
                c.getStatus()!=null ? c.getStatus().name():null,
                c.getConnectedAt()!=null ? c.getConnectedAt().toString():null,
                expired
        );
    }



}
