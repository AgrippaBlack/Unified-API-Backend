package com.example.UnifiedAPI.service;

import com.example.UnifiedAPI.entity.FieldMapping;
import com.example.UnifiedAPI.entity.Pipeline;
import com.example.UnifiedAPI.exception.InvalidOperationException;
import com.example.UnifiedAPI.exception.ResourceNotFoundException;
import com.example.UnifiedAPI.repository.FieldMappingRepository;
import com.example.UnifiedAPI.repository.PipelineRepository;
import com.example.UnifiedAPI.util.AuthContext;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class FieldMappingService {

    private final ObjectMapper objectMapper;
    private final PipelineRepository pipelineRepository;
    private final AuthContext authContext;
    private final FieldMappingRepository fieldMappingRepository;

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBER')")
    public List<Map<String,Object>> saveMapping(Long pipelineId , String jsonMappings)
    {
        Long tenantId = authContext.getTenantId();

        Pipeline pipeline = pipelineRepository.findByIdAndTenantId(pipelineId,tenantId).orElseThrow(()->new ResourceNotFoundException("No PipeLine found with this Tenant "));

        List<Map<String,Object>> parsedRules = jsonToList(jsonMappings);

        if(parsedRules.isEmpty())
        {
            throw new InvalidOperationException("Mapping Rules Cannot be empty");
        }

        Optional<FieldMapping> existing = fieldMappingRepository.findByPipelineIdAndPipelineTenantId(pipelineId , tenantId);

        FieldMapping mapping = existing.orElseGet(FieldMapping::new);

        mapping.setPipeline(pipeline);
        mapping.setMappingRules(jsonMappings);

        if(existing.isPresent())
        {
            mapping.setVersion(mapping.getVersion()+1);
        }

        fieldMappingRepository.save(mapping);
        pipeline.setCurrentVersion(mapping.getVersion());
        pipelineRepository.save(pipeline);
        return parsedRules;

    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBER', 'VIEWER')")
    public List<Map<String,Object>> getMappings(Long pipelineId)
    {
        Long tenantId = authContext.getTenantId();

       pipelineRepository.findByIdAndTenantId(pipelineId,tenantId).orElseThrow(()->new ResourceNotFoundException("Pipeline not found"));

       Optional<FieldMapping> mapping = fieldMappingRepository.findByPipelineIdAndPipelineTenantId(pipelineId , tenantId);

       if(mapping.isEmpty())
       {
           return new ArrayList<>();
       }

       return jsonToList(mapping.get().getMappingRules());
    }

    public int getMappingVersion(Long pipelineId)
    {
        Long tenantId = authContext.getTenantId();

        pipelineRepository.findByIdAndTenantId(pipelineId,tenantId).orElseThrow(()->new ResourceNotFoundException("Pipeline not found"));

        return fieldMappingRepository.findByPipelineIdAndPipelineTenantId(pipelineId , tenantId).map(FieldMapping::getVersion).orElse(0);
    }

    private List<Map<String,Object>> jsonToList(String json)
    {
        try {
            return objectMapper.readValue(json, new TypeReference<List<Map<String, Object>>>() {});

        }
        catch(Exception e)
        {
            throw new InvalidOperationException("Invalid Mapping rules JSON : " + e.getMessage());
        }
    }

}

LinkedList
