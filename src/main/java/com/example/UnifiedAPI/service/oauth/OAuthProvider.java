package com.example.UnifiedAPI.service.oauth;

import com.example.UnifiedAPI.entity.ConnectorDefinition;

import java.util.Map;

public interface OAuthProvider {

    String getProviderId();

    String buildAuthorizationUrl(ConnectorDefinition connector , String state , String redirectUri , String codeChallenge);

    Map<String,String> exchangeCodeForTokens(ConnectorDefinition connector , String authCode , String redirectUri , String codeVerifier);

    Map<String,String> refreshAccessToken(ConnectorDefinition connector , String refreshToken);

}
