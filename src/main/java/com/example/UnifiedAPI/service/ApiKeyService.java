package com.example.UnifiedAPI.service;

import com.example.UnifiedAPI.entity.ApiKey;
import com.example.UnifiedAPI.entity.Tenant;
import com.example.UnifiedAPI.entity.User;
import com.example.UnifiedAPI.exception.InvalidOperationException;
import com.example.UnifiedAPI.exception.ResourceNotFoundException;
import com.example.UnifiedAPI.repository.ApiKeyRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApiKeyService {

    private static final Logger log = LoggerFactory.getLogger(ApiKeyService.class);
    private static final String KEY_PREFIX = "uap_live_";
    private final ApiKeyRepository apiKeyRepository;

    @Transactional
    public CreateResult createKey(User user , Tenant tenant,String name , LocalDateTime expiresAt)
    {
        try{
            return generateAndSave(user , tenant , name , expiresAt);
        }
        catch(DataIntegrityViolationException e)
        {
            log.warn("Hash Collision on API Key creation , retrying");
            return generateAndSave(user, tenant , name , expiresAt);
        }
    }

    private CreateResult generateAndSave(User user , Tenant tenant , String name , LocalDateTime expiresAt)
    {
        String plainText = generatePlaintextKey();
        String hash = hashKey(plainText);
        String prefix = plainText.substring(0,Math.min(plainText.length(),17));

        ApiKey apiKey = new ApiKey();
        apiKey.setUser(user);
        apiKey.setTenant(tenant);
        apiKey.setName(name);
        apiKey.setKeyHash(prefix);
        apiKey.setKeyPrefix(prefix);
        apiKey.setExpiresAt(expiresAt);
        apiKey.setCreatedAt(LocalDateTime.now());
        apiKeyRepository.save(apiKey);

        log.info("API Key Created for user {} with Name {}");
        return new CreateResult(apiKey,plainText);
    }

    public List<ApiKey> listKeysForUser(Long userId)
    {
        return apiKeyRepository.findByUser_IdAndRevokedFalse(userId);
    }

    @Transactional
    public void revokeKey(Long userId , Long keyId)
    {
        ApiKey key = apiKeyRepository.findByIdAndUser_Id(keyId,userId)
                .orElseThrow(()->new ResourceNotFoundException("No such API Key found for this user "));
        if(key.isRevoked())
        {
            throw new InvalidOperationException("API Key Already revoked");
        }

        key.revoke();

        apiKeyRepository.save(key);

        log.info("API Key {} revoked by user {}",keyId,userId);


    }

    @Transactional
    public ApiKey validateKey(String plainText)
    {
        if(plainText==null || !plainText.startsWith(KEY_PREFIX))
        {
            return null ;
        }

        String hash = hashKey(plainText);
        ApiKey key = apiKeyRepository.findByKeyHash(hash).orElse(null);

        if (key == null || !key.isValid()) {
            return null;
        }

        apiKeyRepository.updateLastUsedAt(key.getId(),LocalDateTime.now());

        return key ;
    }

    private String generatePlaintextKey()
    {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String randomBytes = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        return KEY_PREFIX+randomBytes;
    }

    private String hashKey(String plainText)
    {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(plainText.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        }
        catch(Exception e)
        {
            throw new RuntimeException("Failed to hash API Key : "+e.getMessage());
        }
    }

    public static class CreateResult {
        private final ApiKey key ;
        private final String plainText ;

        public CreateResult(ApiKey key, String plainText) {
            this.key = key;
            this.plainText = plainText;
        }

        public ApiKey getKey() {
            return key;
        }

        public String getPlainText() {
            return plainText;
        }
    }




}
