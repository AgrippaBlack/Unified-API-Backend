package com.example.UnifiedAPI.service;

import com.example.UnifiedAPI.entity.RefreshToken;
import com.example.UnifiedAPI.entity.Tenant;
import com.example.UnifiedAPI.entity.User;
import com.example.UnifiedAPI.exception.InvalidOperationException;
import com.example.UnifiedAPI.exception.ResourceNotFoundException;
import com.example.UnifiedAPI.repository.RefreshTokenRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import jakarta.servlet.http.HttpServletRequest;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private static final Logger log = LoggerFactory.getLogger(RefreshTokenService.class);

    private final RefreshTokenRepository refreshTokenRepository ;

    private final DeviceInfoParser deviceInfoParser;

    @Value("${refresh.tokem.lifetime.days:30}")
    private int refreshTokenLifetimeDays ;

    @Transactional
    public String issueNewFamily(User user , Tenant tenant , HttpServletRequest request)
    {
        String plainText = generateTokenString();
        String hash = hashToken(plainText);
        String familyId = UUID.randomUUID().toString();

        RefreshToken token = new RefreshToken();

        token.setTokenHash(hash);
        token.setUser(user);
        token.setTenant(tenant);
        token.setFamilyId(familyId);
        token.setParent(null);
        token.setCreatedAt(LocalDateTime.now());

        token.setExpiresAt(LocalDateTime.now().plusDays(refreshTokenLifetimeDays));

        if (request != null) {
            DeviceInfoParser.DeviceInfo info = deviceInfoParser.parse(request);
            token.setUserAgent(info.userAgent);
            token.setIpAddress(info.ipAddress);
            token.setBrowserName(info.browserName);
            token.setOsName(info.osName);
            token.setDeviceType(info.deviceType);
        }

        refreshTokenRepository.save(token);

        log.info("New Refresh Token family {} created for user {}",familyId,user.getId());

        return plainText;
    }

    @Transactional
    public RotationResult rotate(String incomingPlainText , HttpServletRequest request)
    {
        String hash = hashToken(incomingPlainText);

        RefreshToken existing = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(()->new ResourceNotFoundException("Invalid Refresh Token"));

        if(existing.isUsed()) {
            log.warn("REUSE DETECTED : token in family {} was already used . Revoking entire family");
            refreshTokenRepository.revokeFamily(existing.getFamilyId(), LocalDateTime.now(), "resue_detected");
            throw new InvalidOperationException("Refresh Token has reuse detected - session revoked");
        }

        if(existing.isRevoked())
        {
           throw new InvalidOperationException("Refresh Token has been revoked");
        }

        if(existing.isExpired())
        {
            throw new InvalidOperationException("Refresh Token has been expired");
        }

        existing.markUsed();
        existing.setLastUsedAt(LocalDateTime.now());
        refreshTokenRepository.save(existing);

        String newPlainText = generateTokenString();
        String newHash = hashToken(newPlainText);

        RefreshToken newToken = new RefreshToken();
        newToken.setTokenHash(newHash);
        newToken.setUser(existing.getUser());
        newToken.setTenant(existing.getTenant());
        newToken.setFamilyId(existing.getFamilyId());
        newToken.setParent(existing);
        newToken.setCreatedAt(LocalDateTime.now());
        newToken.setExpiresAt(LocalDateTime.now().plusDays(refreshTokenLifetimeDays));

        if(request!=null)
        {
            DeviceInfoParser.DeviceInfo info = deviceInfoParser.parse(request);
            newToken.setUserAgent(info.userAgent);
            newToken.setIpAddress(info.ipAddress);
            newToken.setBrowserName(info.browserName);
            newToken.setOsName(info.osName);
            newToken.setDeviceType(info.deviceType);
        }

        refreshTokenRepository.save(newToken);

        log.info("Refresh token rotated in family {} for user {}",existing.getFamilyId(),existing.getUser().getId());

        return new RotationResult(newPlainText,existing.getUser(),existing.getTenant());
    }

    @Transactional
    public void revokeAllForUser(Long userId)
    {
        refreshTokenRepository.revokeAllForUser(userId , LocalDateTime.now() , "logout_all_devices");
        log.info("All refresh tokens revoked for user {}",userId);
    }

    @Transactional
    public void revokeByToken(String refreshTokenPlainText , String reason)
    {
        String hash = hashToken(refreshTokenPlainText);
        RefreshToken token = refreshTokenRepository.findByTokenHash(hash).orElse(null);
        if(token==null)
        {
            return ;
        }

        refreshTokenRepository.revokeFamily(token.getFamilyId(),LocalDateTime.now(),reason);

        log.info("Refresh Tokens Family : {} revoked because of reason : {}",token.getFamilyId(),reason);
    }

    public List<RefreshToken> listActiveSessions(Long userId)
    {
        return refreshTokenRepository.findActiveSessionForUser(userId,LocalDateTime.now());
    }

    @Transactional
    public void revokeSession(Long userId , String familyId)
    {
        List<RefreshToken> familyTokens = refreshTokenRepository.findByFamilyId(familyId);

        if(familyTokens.isEmpty())
        {
            throw new ResourceNotFoundException("Session Not found");
        }

        boolean belongsToUser = familyTokens.stream().allMatch(t->t.getUser().getId().equals(userId));

        if(!belongsToUser)
        {
            throw new InvalidOperationException("This Family does not belong to this user");
        }

        refreshTokenRepository.revokeFamily(familyId,LocalDateTime.now(),"user_revoked");
        log.info("Family {} revoked by user {}",familyId,userId);
    }


    private String generateTokenString()
    {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hashToken(String plainText)
    {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(plainText.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        }
        catch(Exception e)
        {
            throw new RuntimeException("Failed to hash refresh token : "+e.getMessage());
        }
    }

    public static class RotationResult {
        private final String newPlaintext ;
        private final User user ;
        private final Tenant tenant ;

        public RotationResult(String newPlaintext , User user ,Tenant tenant)
        {
            this.newPlaintext = newPlaintext;
            this.user = user ;
            this.tenant = tenant ;
        }

        public String getNewPlaintext() {
            return newPlaintext;
        }

        public User getUser() {
            return user;
        }

        public Tenant getTenant() {
            return tenant;
        }
    }


}

