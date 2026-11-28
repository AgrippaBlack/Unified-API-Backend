package com.example.UnifiedAPI.controller;

import com.example.UnifiedAPI.dto.TargetEndpointRequest;
import com.example.UnifiedAPI.dto.TargetEndpointResponse;
import com.example.UnifiedAPI.service.TargetEndpointService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/targets")
@RequiredArgsConstructor
public class TargetEndpointController {

    private final TargetEndpointService targetEndpointService;

    @PostMapping
    public ResponseEntity<TargetEndpointResponse> create(@Valid @RequestBody TargetEndpointRequest request)
    {
        return ResponseEntity.ok(targetEndpointService.create(request));
    }

    @GetMapping
    public ResponseEntity<Page<TargetEndpointResponse>> getAll(Pageable pageable)
    {
        return ResponseEntity.ok(targetEndpointService.getAll(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TargetEndpointResponse> getById(@PathVariable Long id)
    {
        return ResponseEntity.ok(targetEndpointService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TargetEndpointResponse> update(@PathVariable Long id , @Valid @RequestBody TargetEndpointRequest request)
    {
        return ResponseEntity.ok(targetEndpointService.update(id,request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String,String>> delete(@PathVariable Long id)
    {
        targetEndpointService.delete(id);
        return ResponseEntity.ok(Map.of("message","Target endpoint deactivated"));
    }





}
