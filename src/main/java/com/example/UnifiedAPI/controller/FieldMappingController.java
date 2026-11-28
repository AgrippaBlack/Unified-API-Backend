package com.example.UnifiedAPI.controller;

import com.example.UnifiedAPI.service.FieldMappingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pipelines/{pipelineId}/mapping")
@RequiredArgsConstructor
public class FieldMappingController {

    private final FieldMappingService fieldMappingService ;


    @PutMapping
    public ResponseEntity<Map<String,Object>> saveMappings(@PathVariable Long pipelineId , @RequestBody String mappingRulesJson)
    {
        List<Map<String,Object>> savedRules = fieldMappingService.saveMapping(pipelineId , mappingRulesJson);
        return ResponseEntity.ok(Map.of("message","Mapping rules Saved succesfully","version",fieldMappingService.getMappingVersion(pipelineId),"mappingRules",savedRules));
    }

    @GetMapping
    public ResponseEntity<Map<String,Object>> getMappings(@PathVariable Long pipelineId)
    {
        List<Map<String,Object>> rules = fieldMappingService.getMappings(pipelineId);

        return ResponseEntity.ok(Map.of("version",fieldMappingService.getMappingVersion(pipelineId),"mapping",rules));
    }

}
