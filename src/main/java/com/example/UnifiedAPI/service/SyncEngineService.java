package com.example.UnifiedAPI.service;

import com.example.UnifiedAPI.entity.*;
import com.example.UnifiedAPI.exception.InvalidOperationException;
import com.example.UnifiedAPI.exception.ResourceNotFoundException;
import com.example.UnifiedAPI.exception.ValidationException;
import com.example.UnifiedAPI.repository.FieldMappingRepository;
import com.example.UnifiedAPI.repository.PipelineRepository;
import com.example.UnifiedAPI.repository.SyncRunRecordRepository;
import com.example.UnifiedAPI.repository.SyncRunRepository;
import com.example.UnifiedAPI.util.AuthContext;
import com.example.UnifiedAPI.util.PipelineStatus;
import com.example.UnifiedAPI.util.SyncRecordStage;
import com.example.UnifiedAPI.util.SyncRunStatus;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class SyncEngineService {

    private static final Logger log = LoggerFactory.getLogger(SyncEngineService.class);
    private final FieldMappingRepository fieldMappingRepository;
    private final EncryptionService encryptionService;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;
    private final AuthContext authContext;
    private final SyncRunRepository syncRunRepository;
    private final PipelineRepository pipelineRepository;
    private final SyncRunRecordRepository syncRunRecordRepository;

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBER')")
    public SyncRun triggerPipeline(Long pipelineId)
    {
        return triggerPipelineForTenant(pipelineId,authContext.getTenantId());
    }
    @Transactional
    public SyncRun triggerPipelineForTenant(Long pipelineId , Long tenantId)
    {

        Pipeline pipeline = pipelineRepository.findByIdAndTenantId(pipelineId,tenantId).orElseThrow(()->new ResourceNotFoundException("No such pipeline found for this tenant ID"));

        if(pipeline.getStatus()!= PipelineStatus.ACTIVE)
        {
            throw new InvalidOperationException("This Pipeline is not Activated");
        }

        FieldMapping fieldMapping = fieldMappingRepository.findByPipelineIdAndPipelineTenantId(pipelineId,tenantId).orElseThrow(()->new ResourceNotFoundException("NO field mappins configured for this pipeline"));

        Set<SyncRunStatus> inFlight = Set.of(
                SyncRunStatus.PENDING,
                SyncRunStatus.FETCHING,
                SyncRunStatus.TRANSFORMING,
                SyncRunStatus.FORWARDING
        );

        syncRunRepository.findFirstByPipelineIdAndStatusIn(pipelineId,inFlight).ifPresent(existing->{
            throw new InvalidOperationException("A run already exists for this pipelin with ID = "+existing.getId()+" status "+existing.getStatus());
        });

        SyncRun run = new SyncRun();
        run.setPipeline(pipeline);
        run.setStatus(SyncRunStatus.PENDING);
        run.setMappingVersion(fieldMapping.getVersion());
        run.setOriginCorrelationId(MDC.get("correlationId"));
        syncRunRepository.save(run);

        log.info("Pipeline {} Triggered manully , created SyncRun {}",pipelineId,run.getId());

        return run ;
     }

    private void deliverToTarget(Map<String, Object> record, TargetEndpoint targetEndpoint) {

        String url = targetEndpoint.getUrl();
        String method = targetEndpoint.getMethod();

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(MediaType.APPLICATION_JSON);

        applyTargetAuth(headers,targetEndpoint);

        HttpEntity<Map<String,Object>> entity = new HttpEntity<>(record,headers);

        try {
            ResponseEntity<String> response ;

            switch(method.toUpperCase())
            {
                case "POST" :
                    response = restTemplate.exchange(url , HttpMethod.POST,entity,String.class);

                    break ;
                case "PUT" :
                    response = restTemplate.exchange(url , HttpMethod.PUT,entity,String.class);

                    break ;
                case "PATCH" :
                    response = restTemplate.exchange(url , HttpMethod.PATCH,entity,String.class);

                    break ;
                default :
                    throw new InvalidOperationException("Unsupported HTTP Method submitted");
            }

            if(!response.getStatusCode().is2xxSuccessful())
            {
                throw new RuntimeException("Target Returned : "+response.getStatusCode());
            }
        }
        catch(Exception e)
        {
           throw new RuntimeException("Delivery to target side failed because : "+e.getMessage());
        }

    }

    private void applyTargetAuth(HttpHeaders headers, TargetEndpoint targetEndpoint) {

        if(targetEndpoint.getAuthType()==null)
        {
            return ;
        }

        String authConfigJson = targetEndpoint.getAuthConfig();

        if(authConfigJson==null)
        {
            return ;
        }

        try {
            String decrypted = encryptionService.decrypt(authConfigJson);
           Map<String,String> parsedAuthConfig =  objectMapper.readValue(decrypted, new TypeReference<Map<String,String>>() {
            });

            switch(targetEndpoint.getAuthType())
            {
                case API_KEY :
                    String headerName = parsedAuthConfig.getOrDefault("headerName","X-API_KEY");
                    String apiKey = parsedAuthConfig.get("apiKey");
                    if(apiKey!=null)
                    {
                        headers.set(headerName,apiKey);
                    }
                    break;

                case BASIC_AUTH :
                    String username = parsedAuthConfig.get("username");
                    String password = parsedAuthConfig.get("password");

                    if(username!=null&&password!=null)
                    {
                        String credentials = Base64.getEncoder().encodeToString((username+":"+password).getBytes());
                        headers.set("Authorization","Basic "+credentials);
                    }
                    break;

                case OAUTH2:
                    String tokenUrl = parsedAuthConfig.get("tokenUrl");
                    String clientId = parsedAuthConfig.get("clientId");
                    String clientSecret = parsedAuthConfig.get("clientSecret");

                    if(tokenUrl!=null&&clientSecret!=null&&clientId!=null)
                    {
                        String token = fetchOAuth2Token(tokenUrl,clientId,clientSecret);

                        headers.set("Authorization","Bearer "+token);
                    }

                    break;

                default:
                    break;
            }
        }
        catch(Exception e)
        {
           log.error("Failed to apply target Auth : {}",e.getMessage());
        }


    }

    private String fetchOAuth2Token(String tokenUrl, String clientId, String clientSecret) {

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        String body = "grant_type=client_credentials&client_id="+clientId+"&client_secret="+clientSecret;

        HttpEntity<String> entity = new HttpEntity<>(body,headers);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(tokenUrl,HttpMethod.POST,entity,Map.class);
            Map<String,Object> responseBody = response.getBody();
            if(responseBody!=null&&responseBody.containsKey("access_token"))
            {
                return (String)responseBody.get("access_token");
            }
            throw new RuntimeException("No access Token found in OAuth2 response");
        }
        catch(Exception e)
        {
            throw new RuntimeException("Failed to fetch OAuth 2 token :"+e.getMessage());
        }

    }

    private Map<String, Object> applyMappingRules(Map<String, Object> record, List<Map<String, Object>> mappingRules) {
        Map<String,Object> transformedRecord = new LinkedHashMap<>();

        for(Map<String,Object> rule : mappingRules)
        {
            List<String> sourceFields = (List<String>)rule.get("sourceFields");
            String targetField = (String)rule.get("targetField");
            Map<String,Object> transform = (Map<String,Object>)rule.get("transform");

            if(sourceFields==null||sourceFields.isEmpty()||targetField==null)
            {
              continue ;
            }
            
            Object sourceValue = getNestedValue(record, sourceFields.get(0));
            if(transform!=null)
            {
                sourceValue = applyTransform(sourceValue,sourceFields,record,transform);
            }

            transformedRecord.put(targetField,sourceValue);
        }
        return transformedRecord;
    }

    private Object applyTransform(Object sourceValue, List<String> sourceFields, Map<String, Object> record, Map<String, Object> transform) {
        String type = (String)transform.get("type");
        Map<String,Object> config = (Map<String, Object>)transform.get("config");

        if(type==null)
        {
            return sourceValue;
        }

        switch(type.toUpperCase())
        {
            case "RENAME" :
                return sourceValue ;
            case "STATIC_VALUE" :
                return config!=null?config.get("value"):sourceValue;
            case "CONCATENATE" :
                StringBuilder sb = new StringBuilder();
                String seperator = config!=null?(String)config.getOrDefault("separator"," "):" ";
                for(String field : sourceFields)
                {
                    Object val = getNestedValue(record , field);
                    if(val!=null)
                    {
                        if(sb.length()>0)
                        {
                            sb.append(seperator);
                        }
                        sb.append(val.toString());
                    }
                }

                return sb.toString();

            case "FORMAT_DATE" :
                return sourceValue!=null? sourceValue.toString():null;

            case "FORMAT_NUMBER" :
                return sourceValue!=null?sourceValue.toString():null;

            case "MATHEMATICAL" :
                if(sourceValue instanceof Number && config!=null)
                {
                    double numValue = ((Number)sourceValue).doubleValue();
                    String operation = (String)config.get("operation");
                    double operand = config.get("operand") instanceof Number?((Number)config.get("operand")).doubleValue():0;

                    switch(operation!=null?operation.toUpperCase():"")
                    {
                        case "MULTIPLY" :
                            return numValue*operand;
                        case "DIVISION" :
                            return operand!=0?numValue/operand:0;
                        case "ADD" :
                            return numValue+operand;
                        case "SUBTRACT" :
                            return numValue-operand;
                        default:
                            return sourceValue;
                    }
                }
                return sourceValue;

            default :
                return sourceValue;
        }
    }

    private Object getNestedValue(Map<String, Object> record, String s) {

        String[] parts = s.split("\\.");
        Object current = record;

        for(String part : parts)
        {
            if(current instanceof Map)
            {
                current = ((Map<String,Object>)current).get(part);
            }
            else {
                return null;
            }
        }

        return current ;

    }

    private List<Map<String, Object>> parseMappingRules(String mappingRules) {
        try {
            return objectMapper.readValue(mappingRules, new TypeReference<List<Map<String, Object>>>() {
            });
        }
        catch (Exception e)
        {
            throw new ValidationException("InValid Mapping Rules , : "+e.getMessage());
        }
    }

    @Transactional
     public void transformRecords(SyncRun syncRun)
     {
         log.info("Transforming Records for Sync Run : {}",syncRun.getId());

         Long tenantId = syncRun.getPipeline().getTenant().getId();
         Long pipelineId = syncRun.getPipeline().getId();

         FieldMapping fieldMapping = fieldMappingRepository.findByPipelineIdAndPipelineTenantId(pipelineId,tenantId)
                 .orElseThrow(()->new ResourceNotFoundException("No such Field Mapping present for this Tenant or Pipeline , please configure it !!"));

         List<Map<String,Object>> mappingRules = parseMappingRules(fieldMapping.getMappingRules());

         List<SyncRunRecord> rawRecords = syncRunRecordRepository.findBySyncRunIdAndStage(syncRun.getId(), SyncRecordStage.RAW);

         int transformed = 0;
         int failed = 0;

         for(SyncRunRecord record : rawRecords)
         {
             try {
                 Map<String,Object> rawMap = objectMapper.readValue(record.getRawJson(), new TypeReference<Map<String, Object>>() {
                 });
                 Map<String,Object> transformedMap = applyMappingRules(rawMap,mappingRules);

                 record.setTransformedJson(objectMapper.writeValueAsString(transformedMap));
                 record.setStage(SyncRecordStage.TRANSFORMED);
                 record.setUpdatedAt(LocalDateTime.now());
                 transformed++;
             } catch (Exception e) {
                 log.warn("Transformation failed for record : {} with error : {}",record.getId(),e.getMessage());;
                 record.setStage(SyncRecordStage.FAILED);
                 record.setErrorMessage(e.getMessage());
                 record.setUpdatedAt(LocalDateTime.now());
                 failed++;
             }
             syncRunRecordRepository.save(record);
         }

         log.info("Sync Run transformation completed for {} , transformedRecords = {} , failedRecords = {}",syncRun.getId(),transformed,failed);
     }

     @Transactional
    public void forwardRecords(SyncRun syncRun)
    {
        log.info("Forwarding records for Sync Run :"+syncRun.getId());

        TargetEndpoint target = syncRun.getPipeline().getTargetEndpoint();
        List<SyncRunRecord> transformedRecords = syncRunRecordRepository
                .findBySyncRunIdAndStage(syncRun.getId(),SyncRecordStage.TRANSFORMED);

        int sentRecords = 0;
        int failedToSendRecords = 0;

        for(SyncRunRecord record : transformedRecords)
        {
            try {
                Map<String,Object> payload = objectMapper.readValue(record.getTransformedJson(), new TypeReference<Map<String, Object>>() {
                });
                deliverToTarget(payload,target);
                record.setStage(SyncRecordStage.FORWARDED);
                record.setUpdatedAt(LocalDateTime.now());
                sentRecords++;
            } catch (Exception e) {
                log.warn("Forward failed for record : {} with Error message ; {}",record.getId(),e.getMessage());
                record.setStage(SyncRecordStage.FAILED);
                record.setUpdatedAt(LocalDateTime.now());
                record.setErrorMessage(e.getMessage());
                failedToSendRecords++;
            }
            syncRunRecordRepository.save(record);
        }

        log.info("Sync Run : {} forwarded completely with {} successfull Forwards and {} failed forwards",syncRun.getId(),sentRecords,failedToSendRecords);
    }





}
