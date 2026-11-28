package com.example.UnifiedAPI.controller;

import com.example.UnifiedAPI.service.PipelineSchemaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pipelines/{pipelineId}/schemas")
@RequiredArgsConstructor
public class PipelineSchemaController {

    private final PipelineSchemaService pipelineSchemaService;

    @PostMapping("/upload")
    public ResponseEntity<Map<String,Object>> uploadSchema(@PathVariable Long pipelineId , @RequestParam String side , @RequestParam("file")MultipartFile file)
    {
        List<Map<String,String>> parsedFields = pipelineSchemaService.uploadSchema(pipelineId , side , file);

        return ResponseEntity.ok(Map.of("message",side.toUpperCase()+" schema uploaded Succesfully"));
    }

    @GetMapping
    public ResponseEntity<Map<String,Object>> getSchema(@PathVariable Long pipelineId , @RequestParam String side)
    {
        List<Map<String , String>> parsedFields = pipelineSchemaService.getSchema(pipelineId , side);

        return ResponseEntity.ok(Map.of("side",side.toUpperCase(),"parsedFields",parsedFields));
    }

    @GetMapping("/all")
    public ResponseEntity<Map<String,List<Map<String,String>>>> getBothSchemas(@PathVariable Long pipelineId)
    {
        return ResponseEntity.ok(pipelineSchemaService.getBothSchemas(pipelineId));
    }

}
