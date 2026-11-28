package com.example.UnifiedAPI.controller;

import com.example.UnifiedAPI.dto.PipelineRequest;
import com.example.UnifiedAPI.dto.PipelineResponse;
import com.example.UnifiedAPI.dto.SyncRunResponse;
import com.example.UnifiedAPI.entity.SyncRun;
import com.example.UnifiedAPI.repository.SyncRunRecordRepository;
import com.example.UnifiedAPI.service.PipelineService;
import com.example.UnifiedAPI.service.SyncEngineService;
import com.example.UnifiedAPI.service.SyncRunService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pipelines")
@RequiredArgsConstructor
public class PipelineController {

    private final PipelineService pipelineService;
    private final SyncEngineService syncEngineService;
    private final SyncRunService syncRunService;

    @PostMapping
    public ResponseEntity<PipelineResponse> create(@Valid @RequestBody PipelineRequest request)
    {
        return ResponseEntity.ok(pipelineService.create(request));
    }

    @GetMapping
    public ResponseEntity<Page<PipelineResponse>> getAll(Pageable pageable)
    {
        return ResponseEntity.ok(pipelineService.getAll(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PipelineResponse> getById(@PathVariable Long id)
    {
        return ResponseEntity.ok(pipelineService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PipelineResponse> update(@PathVariable Long id , @Valid @RequestBody PipelineRequest request)
    {
        return ResponseEntity.ok(pipelineService.update(id,request));
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Map<String,String>> delete(@PathVariable Long id)
    {
        pipelineService.delete(id);
        return ResponseEntity.ok(Map.of("message","Pipeline Archieved Succesfully"));
    }

    @PostMapping("/{id}/toggle")
    public ResponseEntity<PipelineResponse> toggle(@PathVariable Long id)
    {
        return ResponseEntity.ok(pipelineService.toggle(id));
    }

    @PostMapping("/{id}/activate")
    public ResponseEntity<PipelineResponse> activate(@PathVariable Long id)
    {
        return ResponseEntity.ok(pipelineService.activate(id));
    }

    @PostMapping("/{id}/run")
    public ResponseEntity<Map<String,Object>> triggerPipeline(@PathVariable Long id)
    {
        SyncRun syncRun = syncEngineService.triggerPipeline(id);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(
                Map.of(
                "syncRunId",syncRun.getId(),
                "status",syncRun.getStatus().name(),
                "pipelineId",id
                )
        );
    }

    @GetMapping("{id}/runs")
    public ResponseEntity<Page<SyncRunResponse>> getRuns(@PathVariable Long id , Pageable pageable){
            return ResponseEntity.ok(syncRunService.findByIdAndTenantId(id,pageable));
}



}
