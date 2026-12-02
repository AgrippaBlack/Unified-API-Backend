package com.example.UnifiedAPI.service;

import com.example.UnifiedAPI.entity.Connection;
import com.example.UnifiedAPI.entity.ConnectorDefinition;
import com.example.UnifiedAPI.entity.OAuthState;
import com.example.UnifiedAPI.entity.Tenant;
import com.example.UnifiedAPI.exception.*;
import com.example.UnifiedAPI.repository.ConnectionRepository;
import com.example.UnifiedAPI.repository.ConnectorDefinitionRepository;
import com.example.UnifiedAPI.repository.OAuthStateRepository;
import com.example.UnifiedAPI.repository.TenantRepository;
import com.example.UnifiedAPI.service.oauth.OAuthProvider;
import com.example.UnifiedAPI.util.AuthType;
import com.example.UnifiedAPI.util.ConnectionStatus;
import com.example.UnifiedAPI.util.Constants;
import lombok.RequiredArgsConstructor;
import org.apache.tomcat.util.bcel.Const;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import org.springframework.http.HttpHeaders;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OAuthService {

    private final ConnectionRepository connectionRepository;
    private final ConnectorDefinitionRepository connectorDefinitionRepository;
    private final TenantRepository tenantRepository;
    private final EncryptionService encryptionService;
    private final Map<String , OAuthProvider> providers;
    private final OAuthStateRepository oAuthStateRepository;

    public OAuthService(ConnectionRepository connectionRepository, ConnectorDefinitionRepository connectorDefinitionRepository, TenantRepository tenantRepository, EncryptionService encryptionService, List<OAuthProvider> providerList , OAuthStateRepository oAuthStateRepository) {
        this.connectionRepository = connectionRepository;
        this.connectorDefinitionRepository = connectorDefinitionRepository;
        this.tenantRepository = tenantRepository;
        this.encryptionService = encryptionService;
        this.providers = providerList.stream().collect(Collectors.toMap(OAuthProvider::getProviderId, Function.identity()));
        this.oAuthStateRepository = oAuthStateRepository;
    }
   @Value("${max.state-expiry}")
    private int MAX_STATE_VALIDATION ;

    @Value("${oauth.redirect.uri}")
    private String redirectUri;

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBER')")
    public String generateAuthUrl(String connectorSlug , Long tenantId , Long userId)
    {
        validateNotBlank(connectorSlug,"Connector Slug");
        validateNotNull(tenantId,"Tenant ID");
        validateNotNull(userId,"User ID");

        ConnectorDefinition connector = connectorDefinitionRepository.findBySlug(connectorSlug)
                .orElseThrow(()->new ConnectorNotFoundException(connectorSlug));

        if(!(connector.getAuthType()==AuthType.OAUTH2))
        {
            throw new InvalidOperationException("Connector does not support OAuth "+connectorSlug);
        }

        validateNotBlank(connector.getAuthUrl(),"Auth Url for "+connectorSlug);
        validateNotBlank(connector.getClientId(),"Client ID for "+connectorSlug);

        OAuthProvider provider = providers.get(connector.getOauthProvider());

        String state = UUID.randomUUID().toString().replace("-","");

        String codeVerifier = generateCodeVerifier();
        String codeChallenge = generateCodeChallenge(codeVerifier);

        OAuthState oAuthState = new OAuthState();

        oAuthState.setState(state);
        oAuthState.setUserId(userId);
        oAuthState.setTenantId(tenantId);
        oAuthState.setConnectorSlug(connectorSlug);
        oAuthState.setCreatedAt(LocalDateTime.now());
        oAuthState.setExpiresAt(LocalDateTime.now().plusMinutes(MAX_STATE_VALIDATION));
        oAuthState.setConsumed(false);
        oAuthStateRepository.save(oAuthState);

        return provider.buildAuthorizationUrl(connector,state,redirectUri,codeChallenge);
    }

    @Transactional
    public void handleCallBack(String authCode , String spapiAuthCode , String state)
    {
        validateNotBlank(state,"State Parameter");

        String oauthCallBackCode = ((authCode!=null)?authCode:spapiAuthCode);

        validateNotBlank(oauthCallBackCode , "Authorization Code");

        OAuthState stored = oAuthStateRepository.findByState(state).orElseThrow(InvalidOAuthStateException::new);

        if(stored.isConsumed())
        {
            throw new InvalidOAuthStateException();
        }

        if(stored.isExpired())
        {
            throw new InvalidOAuthStateException();
        }

        stored.markConsumed();

        oAuthStateRepository.save(stored);

        ConnectorDefinition connector = connectorDefinitionRepository.findBySlug(stored.getConnectorSlug()).orElseThrow(()->new ConnectorNotFoundException(stored.getConnectorSlug()));

        OAuthProvider provider = resolveProvider(connector);

        String codeVerifier = stored.getCodeVerifier();

        Map<String,String> tokens = provider.exchangeCodeForTokens(connector,oauthCallBackCode,redirectUri,codeVerifier);

        Tenant tenant = tenantRepository.findById(stored.getTenantId()).orElseThrow(()->new TenantNotFoundException(stored.getTenantId()));

        Connection connection = findOrCreateConnection(tenant,connector);

        updateConnectionTokens(connection,tokens);
    }

    @Transactional
    public OAuthProvider resolveProvider(ConnectorDefinition connector) {
        String providerId = connector.getOauthProvider();

        if((providerId==null)||(providerId.isBlank()))
        {
            providerId="generic";
        }

        OAuthProvider provider = providers.get(providerId);

        if(provider==null)
        {
            throw new ValidationException("No OAuth Registered of this type : "+providerId+" connector: "+connector.getSlug());
        }
        return provider;
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBER')")
    public void disconnect(String connectorSlug , Long tenantId)
    {
        validateNotBlank(connectorSlug,"Connection Slug");
        validateNotNull(tenantId,"Tenant ID");

        ConnectorDefinition connector = connectorDefinitionRepository.findBySlug(connectorSlug).orElseThrow(()->new ConnectorNotFoundException(connectorSlug));

        Connection connection = connectionRepository.findByTenantIdAndConnectorDefinitionId(tenantId , connector.getId())
                .orElseThrow(()->new ResourceNotFoundException("No active connections found for : "+connectorSlug));

        connection.setStatus(ConnectionStatus.DISCONNECTED);
        connectionRepository.save(connection);
    }

    //Renew Access Token using Refresh Token

       @Transactional
       public Connection refreshToken(Long connectionId,Long tenantId)
       {
           Connection connection = connectionRepository.findByTenantIdAndId(tenantId,connectionId).orElseThrow(()->new ResourceNotFoundException("No such connection found with this tenant"));

           if(connection.getRefreshToken()==null||connection.getRefreshToken().isBlank())
           {
               throw new ValidationException("No refresh token found for this connection "+connectionId);
           }

           ConnectorDefinition connector = connection.getConnectorDefinition();

           OAuthProvider provider = resolveProvider(connector);

           String decryptedRefreshToken = encryptionService.decrypt(connection.getRefreshToken());

           Map<String,String> tokens = provider.refreshAccessToken(connector,decryptedRefreshToken);

           connection.setAccessToken(encryptionService.encrypt(tokens.get(Constants.TOKEN_ACCESS)));

           if(tokens.get(Constants.TOKEN_REFRESH)!=null)
           {
               connection.setRefreshToken(encryptionService.encrypt(tokens.get(Constants.TOKEN_REFRESH)));
           }

           connection.setTokenExpiresAt(LocalDateTime.now().plusSeconds(Long.parseLong(tokens.getOrDefault(Constants.TOKEN_EXPIRES,Constants.DEFAULT_EXPIRES_IN))));

           return connectionRepository.save(connection);
       }


        //Find or Create Connection

        private Connection findOrCreateConnection (Tenant tenant , ConnectorDefinition connector)
        {
            Optional<Connection> existing = connectionRepository.findByTenantIdAndConnectorDefinitionId(tenant.getId(),connector.getId());
            Connection connection = existing.orElseGet(Connection::new);
            connection.setTenant(tenant);
            connection.setConnectorDefinition(connector);
            return connection;
        }

        private void updateConnectionTokens(Connection connection , Map<String,String> tokens)
        {
            connection.setAccessToken(encryptionService.encrypt(tokens.get(Constants.TOKEN_ACCESS)));

            if(tokens.get(Constants.TOKEN_REFRESH)!=null)
            {
                connection.setRefreshToken(encryptionService.encrypt(tokens.get(Constants.TOKEN_REFRESH)));

            }

            connection.setTokenExpiresAt(LocalDateTime.now().plusSeconds(Long.parseLong(tokens.getOrDefault(Constants.TOKEN_EXPIRES,Constants.DEFAULT_EXPIRES_IN))));

            connection.setStatus(ConnectionStatus.ACTIVE);
            connectionRepository.save(connection);
        }

        private void validateNotBlank(String value , String fieldName)
        {
            if(value==null||value.isBlank())
            {
                throw new ValidationException(fieldName+" cannot be empty");
            }
        }

        private void validateNotNull(Object value , String fieldName)
        {
            if(value==null)
            {
                throw new ValidationException(fieldName+" cannot be null");
            }
        }

        private String generateCodeVerifier()
        {
            SecureRandom random = new SecureRandom();
            byte[] bytes = new byte[32];
            random.nextBytes(bytes);
            return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        }

        private String generateCodeChallenge(String verifier)
        {
            try {
                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                byte[] hash = digest.digest(verifier.getBytes(StandardCharsets.UTF_8));
                return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
            }
            catch(Exception e)
            {
                throw new RuntimeException("FAILED to generate PKCE Challenge : "+e.getMessage(),e);
            }
        }



    };

