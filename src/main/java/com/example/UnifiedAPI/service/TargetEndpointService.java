package com.example.UnifiedAPI.service;

import com.example.UnifiedAPI.dto.TargetEndpointRequest;
import com.example.UnifiedAPI.dto.TargetEndpointResponse;
import com.example.UnifiedAPI.entity.TargetEndpoint;
import com.example.UnifiedAPI.entity.Tenant;
import com.example.UnifiedAPI.exception.DuplicateResourceException;
import com.example.UnifiedAPI.exception.InvalidOperationException;
import com.example.UnifiedAPI.exception.ResourceNotFoundException;
import com.example.UnifiedAPI.exception.ValidationException;
import com.example.UnifiedAPI.repository.TargetEndpointRepository;
import com.example.UnifiedAPI.repository.TenantRepository;
import com.example.UnifiedAPI.util.AuthContext;
import com.example.UnifiedAPI.util.AuthType;
import com.example.UnifiedAPI.util.TargetStatus;
import com.example.UnifiedAPI.util.TargetType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TargetEndpointService {

    private final TargetEndpointRepository targetEndpointRepository;
    private final TenantRepository tenantRepository;
    private final EncryptionService encryptionService;
    private final AuthContext authContext;

    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBER')")
    public TargetEndpointResponse create(TargetEndpointRequest request) {
        Long tenantId = authContext.getTenantId();

        targetEndpointRepository.findByTenantIdAndName(tenantId, request.getName())
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Target Endpoint with name " + request.getName() + " already exists");
                });
        TargetType type = parseTargetType(request.getType());
        validateByType(request, type);

        Tenant tenant = tenantRepository.findById(tenantId).orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        TargetEndpoint target = new TargetEndpoint();
        target.setTenant(tenant);
        target.setName(request.getName());
        target.setType(type);
        target.setStatus(TargetStatus.ACTIVE);
        target.setValidated(false);

        applyFields(target, request, type);

        targetEndpointRepository.save(target);

        return buildResponse(target);

    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBER')")
    public TargetEndpointResponse update(Long id, TargetEndpointRequest request) {
        Long tenantId = authContext.getTenantId();

        TargetEndpoint target = targetEndpointRepository.findByTenantIdAndId(tenantId, id)
                .orElseThrow(() -> new ResourceNotFoundException("Target endpoint not found"));

        targetEndpointRepository.findByTenantIdAndName(tenantId, request.getName())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new DuplicateResourceException("Target endpoint with name " + request.getName() + " already existis");
                    }

                });

        TargetType type = parseTargetType(request.getType());
        validateByType(request, type);

        target.setName(request.getName());
        target.setType(type);
        target.setValidated(false);

        applyFields(target, request, type);

        targetEndpointRepository.save(target);

        return buildResponse(target);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long id) {
        Long tenantId = authContext.getTenantId();

        TargetEndpoint target = targetEndpointRepository.findByTenantIdAndId(tenantId, id)
                .orElseThrow(() -> new ResourceNotFoundException("Target Endpoint not found"));

        target.setStatus(TargetStatus.INACTIVE);
        targetEndpointRepository.save(target);
    }

    private void applyFields(TargetEndpoint target, TargetEndpointRequest request, TargetType type) {
        if (type == TargetType.HTTP) {
            target.setUrl(request.getUrl());
            target.setMethod(request.getMethod());
            target.setPayloadFormat(request.getPayloadFormat());
            target.setCustomHeaders(request.getCustomHeader());

            if (request.getAuthType() != null && !request.getAuthType().isBlank()) {
                target.setAuthType(AuthType.valueOf(request.getAuthType()));
                target.setAuthConfig(encryptionService.encrypt(request.getAuthConfig()));

            }
            target.setFileFormat(null);
            target.setStorageConfig(null);
            target.setFileNamePattern(null);
        } else if (type == TargetType.FILE) {

            target.setFileFormat(request.getFileFormat());
            target.setStorageConfig(encryptionService.encrypt(request.getStorageConfig()));
            target.setFileNamePattern(request.getFileNamePattern());
            target.setUrl(null);
            target.setMethod(null);
            target.setPayloadFormat(null);
            target.setCustomHeaders(null);
            target.setAuthConfig(null);
            target.setAuthType(null);


        }
    }

    private void validateByType(TargetEndpointRequest request, TargetType type) {
        if (type == TargetType.HTTP) {
            if (request.getUrl() == null || request.getUrl().isBlank()) {
                throw new ValidationException("URL is required for Http Targets");
            }
            if (request.getMethod() == null || request.getMethod().isBlank()) {
                throw new ValidationException("Method is required for Http Target");
            }
            if (request.getPayloadFormat() == null || request.getPayloadFormat().isBlank()) {
                throw new ValidationException("Payload format is required");
            }
        } else if (type == TargetType.FILE) {
            if (request.getFileFormat() == null || request.getFileFormat().isBlank()) {
                throw new ValidationException("File format is required for file");
            }
            if (request.getStorageConfig() == null || request.getStorageConfig().isBlank()) {
                throw new ValidationException("Storage Confi is required");
            }
            if (request.getFileNamePattern() == null || request.getFileNamePattern().isBlank()) {
                throw new ValidationException("File name patter is required");
            }
        }

        if (request.getAuthType() != null && !request.getAuthType().isBlank()) {
            if (request.getAuthConfig() == null || request.getAuthConfig().isBlank()) {
                throw new ValidationException("Auth config is required when auth is specified");
            }
        }

    }

    private TargetType parseTargetType(String type) {
        try {
            return TargetType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidOperationException("Invalid Target type : " + type + " ust be HTTP or file Type");
        }
    }

    private TargetEndpointResponse buildResponse(TargetEndpoint target) {
        return new TargetEndpointResponse(
                target.getId(),
                target.getName(),
                target.getType().toString(),
                target.getUrl(),
                target.getMethod(),
                target.getPayloadFormat(),
                target.getCustomHeaders(),
                target.getAuthType() != null ? target.getAuthType().toString():null,
                target.getFileFormat(),
                target.getFileNamePattern(),
                target.isValidated(),
                target.getLastValidatedAt() != null ? target.getLastValidatedAt().toString() : null,
                target.getStatus().toString(),
                target.getCreatedAt() != null ? target.getCreatedAt().toString() : null

        );
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBER', 'VIEWER')")
    public TargetEndpointResponse getById(Long id) {

        Long tenantId = authContext.getTenantId();

        TargetEndpoint target = targetEndpointRepository.findByTenantIdAndId(tenantId,id)
                .orElseThrow(()->new ResourceNotFoundException("Target endpoint not found"));

        return buildResponse(target);

    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBER', 'VIEWER')")
    public Page<TargetEndpointResponse> getAll(Pageable pageable) {

        Long tenantId = authContext.getTenantId();

        return targetEndpointRepository.findByTenantId(tenantId , pageable)
                .map(this::buildResponse);
    }
}





