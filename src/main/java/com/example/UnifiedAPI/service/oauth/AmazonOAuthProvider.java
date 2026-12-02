package com.example.UnifiedAPI.service.oauth;

import com.example.UnifiedAPI.entity.ConnectorDefinition;
import com.example.UnifiedAPI.service.ExternalHttpClient;
import com.example.UnifiedAPI.util.Constants;
import org.apache.commons.collections4.MultiValuedMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component
public class AmazonOAuthProvider implements OAuthProvider{

    private final RestTemplate restTemplate;

    private final ExternalHttpClient externalHttpClient;

    private Integer checkSum = 0;

    @Value("${amazon.app.id}")
    private String amazonAppId ;

    public AmazonOAuthProvider(RestTemplate restTemplate , ExternalHttpClient externalHttpClient) {
        this.restTemplate = restTemplate;
        this.externalHttpClient = externalHttpClient;
    }


    @Override
    public String getProviderId() {
        return "amazon";
    }

    @Override
    public String buildAuthorizationUrl(ConnectorDefinition connector, String state, String redirectUri , String codeChallenge) {
        StringBuilder url = new StringBuilder();
        String appId ;
        if(amazonAppId!=null&&!amazonAppId.isBlank())
        {
            appId = amazonAppId;
        }
        else {
            appId = connector.getClientId();
        }
        url.append(connector.getAuthUrl());
        url.append("?application_id=").append(appId);
        url.append("&state=").append(state);
        url.append("&redirect_uri=").append(redirectUri);

        if(codeChallenge!=null && !codeChallenge.isBlank())
        {
            url.append("&code_challenge=").append(codeChallenge);
            url.append("&code_challenge_method=S256");
        }

        return url.toString();
    }

    @Override
    public Map<String, String> exchangeCodeForTokens(ConnectorDefinition connector, String authCode, String redirectUri , String codeVerifier) {
        MultiValueMap<String,String> body = new LinkedMultiValueMap<>();
        body.add("grant_type","authorization_code");
        body.add("code",authCode);
        body.add("redirect_uri",redirectUri);
        body.add("client_id",connector.getClientId());
        body.add("client_secret",connector.getClientSecret());
        if (codeVerifier != null && !codeVerifier.isBlank()) {
            body.add("code_verifier", codeVerifier);
        }
        return postForTokens(body,connector.getTokenUrl());
    }

    private Map<String, String> postForTokens(MultiValueMap<String, String> body, String tokenUrl) {

        Map<String,Object> responseBody;

        try {
            responseBody = externalHttpClient.postForm("oauthRefresh" , tokenUrl , body , Map.class);
        }
        catch(Exception e)
        {
            throw new RuntimeException("Something went wrong while exchanging tokens");
        }

        if(responseBody==null||!responseBody.containsKey(Constants.TOKEN_ACCESS))
        {
            throw new RuntimeException("No access token found while exchanging token");
        }

        Map<String,String> tokens = new HashMap<>();
        tokens.put(Constants.TOKEN_ACCESS,(String)responseBody.get(Constants.TOKEN_ACCESS));

        if(responseBody.containsKey(Constants.TOKEN_REFRESH))
        {
            tokens.put(Constants.TOKEN_REFRESH,(String)responseBody.get(Constants.TOKEN_REFRESH));
        }

        if(responseBody.containsKey(Constants.TOKEN_EXPIRES))
        {
            tokens.put(Constants.TOKEN_EXPIRES,String.valueOf(responseBody.get(Constants.TOKEN_EXPIRES)));
        }
        else {
            tokens.put(Constants.TOKEN_EXPIRES,Constants.DEFAULT_EXPIRES_IN);
        }

        return tokens;

    }

    @Override
    public Map<String, String> refreshAccessToken(ConnectorDefinition connector, String refreshToken) {
        MultiValueMap<String,String> body = new LinkedMultiValueMap<>();
        body.add("grant_type","refresh_token");
        body.add("client_id",connector.getClientId());
        body.add("client_secret",connector.getClientSecret());
        return postForTokens(body,connector.getTokenUrl());
    }
}
