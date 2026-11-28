package com.example.UnifiedAPI.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;



@RestController
@RequestMapping("/api")
public class Health {
  @GetMapping("/health")
  public Map<String,String> health() {
      return Map.of(
        "status","Working"
      );
  }
  
}
