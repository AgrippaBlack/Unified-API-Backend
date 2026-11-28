package com.example.UnifiedAPI.service;

import com.example.UnifiedAPI.entity.Pipeline;
import com.example.UnifiedAPI.entity.PipelineSchema;
import com.example.UnifiedAPI.exception.InvalidOperationException;
import com.example.UnifiedAPI.exception.ResourceNotFoundException;
import com.example.UnifiedAPI.repository.PipelineRepository;
import com.example.UnifiedAPI.repository.PipelineSchemaRepository;
import com.example.UnifiedAPI.util.AuthContext;
import com.example.UnifiedAPI.util.DiscoveryMethod;
import com.example.UnifiedAPI.util.SchemaSide;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PipelineSchemaService {

    private final PipelineSchemaRepository pipelineSchemaRepository;
    private final PipelineRepository pipelineRepository;
    private final SchemaParserService schemaParserService;
    private final AuthContext authContext;
    private final ObjectMapper objectMapper;

    // Upload and Parse Schema

    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBER')")
    public List<Map<String,String>> uploadSchema(Long pipelineId , String side , MultipartFile file)
    {
        Long tenantId = authContext.getTenantId();

        Pipeline pipeline = pipelineRepository.findByIdAndTenantId(pipelineId,tenantId).orElseThrow(()->new ResourceNotFoundException("Pipeline not found"));

        SchemaSide schemaSide = parseSide(side);

        String parsedFieldJson = schemaParserService.parseFile(file);

        Optional<PipelineSchema> existing = pipelineSchemaRepository.findByPipelineIdAndSide(pipelineId,schemaSide);

        PipelineSchema schema = existing.orElseGet(PipelineSchema::new);

        schema.setPipeline(pipeline);
        schema.setSide(schemaSide);

        schema.setDiscoveryMethod(DiscoveryMethod.FILE_UPLOAD);

        schema .setParsedFields(parsedFieldJson);

        schema.setRawSamplePath(null);

        pipelineSchemaRepository.save(schema);

        return jsonToList(parsedFieldJson);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBER' , 'VIEWER')")
    public List<Map<String,String>> getSchema(Long pipelineId , String side)
    {
        Long tenantId = authContext.getTenantId();

        pipelineRepository.findByIdAndTenantId(pipelineId,tenantId).orElseThrow(()->new ResourceNotFoundException("Pipeline Not found"));

        SchemaSide schemaSide = parseSide(side);

        PipelineSchema schema = pipelineSchemaRepository.findByPipelineIdAndSide(pipelineId,schemaSide).orElseThrow(()->new ResourceNotFoundException("No "+schemaSide + " schema found for this pipeline . Upload a file first"));

        return jsonToList(schema.getParsedFields());
    }

    // Get both Schemas

    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBER' , 'VIEWER')")
    public Map<String , List<Map<String,String>>> getBothSchemas(Long pipelineId)
    {
        Long tenantId = authContext.getTenantId();

        pipelineRepository.findByIdAndTenantId(pipelineId,tenantId).orElseThrow(()->new ResourceNotFoundException("Pipeline not found"));

        List<PipelineSchema> schemas = pipelineSchemaRepository.findByPipelineId(pipelineId);

        Map<String,List<Map<String,String>>> result = new HashMap<>();

        for(PipelineSchema schema : schemas)
        {
            result.put(schema.getSide().toString(),jsonToList(schema.getParsedFields()));
        }

        return result ;
    }

    private SchemaSide parseSide(String side)
    {
        try {
            return SchemaSide.valueOf(side.toUpperCase());
        }
        catch(IllegalArgumentException e)
        {
            throw new InvalidOperationException("Invalid Side : "+ side + ". Must be SOURCE or Target");
        }
    }

    private List<Map<String,String>> jsonToList(String json)
    {
        try {
            return objectMapper.readValue(json, new TypeReference<List<Map<String, String>>>() {
            });
        }
        catch(Exception e)
        {
            throw new InvalidOperationException("Failed to parse Schema Fields : "+e.getMessage());
        }
    }


}
