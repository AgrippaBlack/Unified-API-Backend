package com.example.UnifiedAPI.service;

import com.example.UnifiedAPI.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@RequiredArgsConstructor
@Component
public class RefreshTokenCleanupScheduler {

    private static final Logger log = LoggerFactory.getLogger("RefreshTokenCleanupScheduler.class");

    private final RefreshTokenRepository refreshTokenRepository ;

    @Scheduled(fixedDelay = 3_600_000)
    @Transactional
    public void deleteExpiredTokens()
    {
        int deleted = refreshTokenRepository.deleteExpiredTokens(LocalDateTime.now());
        if(deleted>0)
        {
            log.info("Deleted Tokens is {} ",deleted);
        }
    }

}

