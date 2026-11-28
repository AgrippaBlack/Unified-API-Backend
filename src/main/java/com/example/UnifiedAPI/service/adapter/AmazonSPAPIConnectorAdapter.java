package com.example.UnifiedAPI.service.adapter;

import com.example.UnifiedAPI.entity.Pipeline;
import com.example.UnifiedAPI.entity.SyncRun;
import com.example.UnifiedAPI.service.EncryptionService;
import com.example.UnifiedAPI.service.OAuthService;
import com.example.UnifiedAPI.util.FetchStatus;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.interceptor.TransactionInterceptor;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Component
@AllArgsConstructor
public class AmazonSPAPIConnectorAdapter implements ConnectorAdapter {

    private final OAuthService oAuthService;
    private final EncryptionService encryptionService;
    private final RestTemplate restTemplate;

    @Override
    public String getAdapterId() {
        return "amazon_spapi";
    }

    @Override
    public void startFetch(SyncRun syncRun) {
        throw new UnsupportedOperationException("Amazon Adapter has not been done yet");
    }

    @Override
    public FetchStatus checkFetch(SyncRun syncRun) {
        throw new UnsupportedOperationException("Amazon Adapter has not been done yet");
    }

    @Override
    public void finalizeFetch(SyncRun syncRun) {
        throw new UnsupportedOperationException("Amazon Adapter has not been done yet");
    }
}
