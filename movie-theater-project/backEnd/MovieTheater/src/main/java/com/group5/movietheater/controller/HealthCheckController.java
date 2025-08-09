package com.group5.movietheater.controller;

import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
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

    private static final String EXPECTED_PONG_RESPONSE = "PONG";
    private static final String REDIS_UP = "UP";
    private static final String REDIS_DOWN = "DOWN";
    private static final String CACHE_ENABLED = "ENABLED";
    private static final String CACHE_FALLBACK = "FALLBACK_MODE";

    private final RedisConnectionFactory redisConnectionFactory;

    @Operation(summary = "Check Redis connection status")
    @GetMapping("/redis")
    public ResponseEntity<ResponseObject> checkRedisHealth() {
        try (RedisConnection connection = redisConnectionFactory.getConnection()) {
            String pong = connection.ping();
            
            if (EXPECTED_PONG_RESPONSE.equals(pong)) {
                return ResponseEntity.ok(new ResponseObject(200, "Redis is healthy", EXPECTED_PONG_RESPONSE));
            } else {
                return ResponseEntity.status(503)
                    .body(new ResponseObject(503, "Redis connection issue", pong));
            }
        } catch (Exception e) {
            return ResponseEntity.status(503)
                .body(new ResponseObject(503, "Redis is down", e.getMessage()));
        }
    }

    @Operation(summary = "Overall system health check")
    @GetMapping("/system")
    public ResponseEntity<ResponseObject> checkSystemHealth() {
        try (RedisConnection connection = redisConnectionFactory.getConnection()) {
            // Check Redis
            String pong = connection.ping();
            
            boolean redisHealthy = EXPECTED_PONG_RESPONSE.equals(pong);
            
            String status = redisHealthy ? "System is healthy" : "Redis connection issues";
            int statusCode = redisHealthy ? 200 : 503;
            
            return ResponseEntity.status(statusCode)
                .body(new ResponseObject(statusCode, status, 
                    java.util.Map.of(
                        "redis", redisHealthy ? REDIS_UP : REDIS_DOWN,
                        "cache", redisHealthy ? CACHE_ENABLED : CACHE_FALLBACK
                    )));
        } catch (Exception e) {
            return ResponseEntity.status(503)
                .body(new ResponseObject(503, "System health check failed", 
                    java.util.Map.of(
                        "redis", REDIS_DOWN,
                        "cache", CACHE_FALLBACK,
                        "error", e.getMessage()
                    )));
        }
    }
}
