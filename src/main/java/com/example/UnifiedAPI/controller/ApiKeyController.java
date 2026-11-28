package com.example.UnifiedAPI.controller;

import com.example.UnifiedAPI.dto.ApiKeyResponse;
import com.example.UnifiedAPI.dto.CreateApiKeyRequest;
import com.example.UnifiedAPI.entity.ApiKey;
import com.example.UnifiedAPI.entity.Tenant;
import com.example.UnifiedAPI.entity.User;
import com.example.UnifiedAPI.exception.ResourceNotFoundException;
import com.example.UnifiedAPI.repository.TenantRepository;
import com.example.UnifiedAPI.repository.UserRepository;
import com.example.UnifiedAPI.service.ApiKeyService;
import com.example.UnifiedAPI.util.AuthContext;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/api/api-keys")
@RequiredArgsConstructor
public class ApiKeyController {

    private final ApiKeyService apiKeyService;
    private final AuthContext authContext;
    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;

    @PostMapping
    public ResponseEntity<ApiKeyResponse> create(@Valid @RequestBody CreateApiKeyRequest requestBody)
    {
        Long userId = authContext.getUserId();
        Long tenantId = authContext.getTenantId();

        User user = userRepository.findById(userId)
                .orElseThrow(()->new ResourceNotFoundException("User not found with this user id : "+userId));
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(()-> new ResourceNotFoundException("Tenant not found with tenant ID : "+tenantId));

        ApiKeyService.CreateResult result = apiKeyService.createKey(user,tenant,requestBody.getName(),requestBody.getExpiresAt());

        ApiKey key = result.getKey();

        ApiKeyResponse response = new ApiKeyResponse(
                key.getId(),
                key.getName(),
                key.getKeyPrefix(),
                key.getLastUsedAt(),
                key.getExpiresAt(),
                key.getCreatedAt(),
                key.isRevoked(),
                result.getPlainText()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<ApiKeyResponse>> list()
    {
        Long userId = authContext.getUserId();
        List<ApiKey> keys = apiKeyService.listKeysForUser(userId);

        List<ApiKeyResponse> response = keys.stream()
                .map(k->new ApiKeyResponse(
                        k.getId(),
                        k.getName(),
                        k.getKeyPrefix(),
                        k.getLastUsedAt(),
                        k.getExpiresAt(),
                        k.getCreatedAt(),
                        k.isRevoked(),
                        null
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String,String>> revoke(@PathVariable Long id)
    {
        Long userId = authContext.getUserId();
        apiKeyService.revokeKey(userId,id);
        return ResponseEntity.ok(Map.of("message","API Key successfully deleted of this ID : "+id));
    }

}
