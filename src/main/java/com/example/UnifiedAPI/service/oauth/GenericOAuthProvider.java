package com.example.UnifiedAPI.service.oauth;

import com.example.UnifiedAPI.entity.ConnectorDefinition;
import com.example.UnifiedAPI.util.Constants;
import org.apache.commons.collections4.MultiValuedMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component
public class GenericOAuthProvider implements OAuthProvider{

    @Autowired
    private RestTemplate restTemplate;
    @Override
    public String getProviderId() {
        return "generic";
    }

    @Override
    public String buildAuthorizationUrl(ConnectorDefinition connector, String state, String redirectUri , String codeChallenge) {
        StringBuilder builder = new StringBuilder();
        builder.append(connector.getAuthUrl());
        builder.append("?client_id=");
        builder.append(connector.getClientId());
        builder.append("&redirect_uri=").append(redirectUri);
        builder.append("&state=").append(state);
        builder.append("&response_type=code");

        if(connector.getScopes()!=null&&!connector.getScopes().isBlank())
        {
            builder.append("&scope=").append(connector.getScopes());
        }

        if(codeChallenge!=null && !codeChallenge.isBlank())
        {
            builder.append("&code_challenge=").append(codeChallenge);
            builder.append("&code_challenge_method=S256");
        }

        return builder.toString();
    }

    @Override
    public Map<String, String> exchangeCodeForTokens(ConnectorDefinition connector, String authCode, String redirectUri , String codeVerifier) {
        MultiValueMap<String,String> body = new LinkedMultiValueMap<>();
        body.add("grant_type","authorization_code");
        body.add("code",authCode);
        body.add("client_id",connector.getClientId());
        body.add("client_secret",connector.getClientSecret());

        if (codeVerifier != null && !codeVerifier.isBlank()) {
            body.add("code_verifier", codeVerifier);
        }

        return postTokenRequest(connector.getTokenUrl(),body);

    }

    private Map<String, String> postTokenRequest(String tokenUrl, MultiValueMap<String, String> body) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", MediaType.APPLICATION_FORM_URLENCODED_VALUE);
        HttpEntity<MultiValueMap<String,String>> entity = new HttpEntity<>(body,headers);

        ResponseEntity<Map> responseEntity;

        try {
            responseEntity = restTemplate.exchange(tokenUrl , HttpMethod.POST ,entity,Map.class);
        }
        catch(Exception e)
        {
            throw new RuntimeException("Error occured while calling token endpoint : "+e.getMessage());
        }

        if(responseEntity.getBody()==null)
        {
            throw new RuntimeException("NO Body received in Response");
        }

        Map<String,Object> responseBody = responseEntity.getBody();

        Map<String,String> tokens = new HashMap<>();
        tokens.put(Constants.TOKEN_ACCESS,(String)responseBody.get(Constants.TOKEN_ACCESS));
        if(!responseBody.containsKey(Constants.TOKEN_REFRESH))
        {
            tokens.put(Constants.TOKEN_REFRESH,(String)responseBody.get(Constants.TOKEN_REFRESH));
        }
        if(!responseBody.containsKey(Constants.TOKEN_EXPIRES))
        {
            tokens.put(Constants.TOKEN_EXPIRES,(String.valueOf(responseBody.get(Constants.TOKEN_EXPIRES))));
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
        body.add("refresh_token",refreshToken);
        body.add("client_id",connector.getClientId());
        body.add("client_secret",connector.getClientSecret());

        return postTokenRequest(connector.getTokenUrl(),body);
    }
}
