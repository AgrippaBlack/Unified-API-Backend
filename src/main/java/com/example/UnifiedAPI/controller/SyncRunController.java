package com.example.UnifiedAPI.controller;

import com.example.UnifiedAPI.dto.SyncRunRecordResponse;
import com.example.UnifiedAPI.dto.SyncRunResponse;
import com.example.UnifiedAPI.service.SyncRunService;
import com.example.UnifiedAPI.util.SyncRecordStage;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sync-runs")
@RequiredArgsConstructor
public class SyncRunController {

    private final SyncRunService syncRunService;

    @GetMapping("/{id}")
    public ResponseEntity<SyncRunResponse> getById(@PathVariable Long id)
    {
        return ResponseEntity.ok(syncRunService.getById(id));
    }

    @GetMapping
    public ResponseEntity<Page<SyncRunResponse>> listAll(Pageable pageable)
    {
        return ResponseEntity.ok(syncRunService.findByTenantId(pageable));
    }

    @GetMapping("/{id}/records")
    public ResponseEntity<Page<SyncRunRecordResponse>> getRecords(
            @PathVariable Long id ,
            @RequestParam(required = false,name = "stage")SyncRecordStage syncRecordStage,
            Pageable pageable
            )
    {
        return ResponseEntity.ok(syncRunService.getRecords(id,syncRecordStage,pageable));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<SyncRunResponse> cancel(@PathVariable Long id)
    {
        return ResponseEntity.ok(syncRunService.cancel(id));
    }

}
