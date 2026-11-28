package com.example.UnifiedAPI.controller;

import com.example.UnifiedAPI.dto.ConnectionResponse;
import com.example.UnifiedAPI.service.ConnectionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/connections")
@RequiredArgsConstructor
@Tag(name = "Connections" , description = "OAuth Integrations With External SYstems")
public class ConnectionController {

   private final ConnectionService connectionService;

   @GetMapping
    public ResponseEntity<Page<ConnectionResponse>> list(Pageable pageable)
   {
       return ResponseEntity.ok(connectionService.listForTenant(pageable));
   }


}
