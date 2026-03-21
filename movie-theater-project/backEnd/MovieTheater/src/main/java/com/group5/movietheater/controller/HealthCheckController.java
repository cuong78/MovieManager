package com.group5.movietheater.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.group5.movietheater.dto.response.ResponseObject;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/health")
@Tag(name = "Health Check", description = "System health check endpoints")
@RequiredArgsConstructor
public class HealthCheckController {

    @Operation(summary = "Overall system health check")
    @GetMapping("/system")
    public ResponseEntity<ResponseObject> checkSystemHealth() {
        return ResponseEntity.ok(new ResponseObject(200, "System is healthy",
                java.util.Map.of("status", "UP")));
    }
}
