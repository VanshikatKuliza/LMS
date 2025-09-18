package com.lms.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v2")
public class HealthController {
    
    @Autowired
    private DataSource dataSource;
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", LocalDateTime.now());
        health.put("service", "Loan Management System API");
        health.put("version", "2.0.0");
        
        // Check database connectivity
        try (Connection connection = dataSource.getConnection()) {
            health.put("database", "UP");
        } catch (Exception e) {
            health.put("database", "DOWN");
            health.put("status", "DEGRADED");
        }
        
        return ResponseEntity.ok(health);
    }
    
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> info() {
        Map<String, Object> info = new HashMap<>();
        info.put("application", "Loan Management System");
        info.put("version", "2.0.0");
        info.put("description", "Production-ready LMS backend with comprehensive loan management");
        info.put("features", new String[]{
            "Customer Management",
            "Loan Creation & Management", 
            "EMI Calculations",
            "Key Fact Sheet Generation",
            "Amortization Schedules",
            "Disbursement Management",
            "Rate Phase Management",
            "Loan Charges",
            "Event History Tracking"
        });
        
        return ResponseEntity.ok(info);
    }
}
