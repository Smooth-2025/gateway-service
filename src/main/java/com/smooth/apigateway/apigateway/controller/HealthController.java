package com.smooth.apigateway.apigateway.controller;

import com.smooth.apigateway.apigateway.service.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
public class HealthController {

    private final RedisService redisService;

    @GetMapping
    public ResponseEntity<ApiHealthResponse> health() {
        try {
            // Redis 연결 상태 확인
            boolean redisAvailable = redisService.isRedisAvailable();

            Map<String, Object> healthData = new HashMap<>();
            healthData.put("service", "api-gateway");
            healthData.put("timestamp", LocalDateTime.now());

            // Redis 상세 정보
            Map<String, Object> redis = new HashMap<>();
            redis.put("status", redisAvailable ? "UP" : "DOWN");
            redis.put("description", redisAvailable ? "Redis 연결 정상" : "Redis 연결 실패");
            healthData.put("redis", redis);

            // 전체 상태 결정
            String overallStatus = redisAvailable ? "UP" : "DEGRADED";

            if (redisAvailable) {
                ApiHealthResponse response = ApiHealthResponse.builder()
                        .code("OK")
                        .message("API Gateway 상태 정상")
                        .data(healthData)
                        .build();

                log.debug("헬스체크 성공: Gateway=UP, Redis=UP");
                return ResponseEntity.ok(response);
            } else {
                ApiHealthResponse response = ApiHealthResponse.builder()
                        .code("DEGRADED")
                        .message("일부 서비스에 문제가 있습니다")
                        .data(healthData)
                        .build();

                log.warn("헬스체크 경고: Gateway=UP, Redis=DOWN");
                return ResponseEntity.status(503).body(response);
            }

        } catch (Exception e) {
            log.error("헬스체크 중 오류 발생", e);

            Map<String, Object> errorData = new HashMap<>();
            errorData.put("service", "api-gateway");
            errorData.put("status", "DOWN");
            errorData.put("timestamp", LocalDateTime.now());
            errorData.put("error", e.getMessage());

            ApiHealthResponse response = ApiHealthResponse.builder()
                    .code("ERROR")
                    .message("헬스체크 실행 중 오류 발생")
                    .data(errorData)
                    .build();

            return ResponseEntity.status(500).body(response);
        }
    }

    @GetMapping("/redis")
    public ResponseEntity<ApiHealthResponse> redisHealth() {
        try {
            boolean isAvailable = redisService.isRedisAvailable();

            Map<String, Object> redisData = new HashMap<>();
            redisData.put("service", "redis");
            redisData.put("timestamp", LocalDateTime.now());
            redisData.put("connection", isAvailable ? "정상" : "실패");

            if (isAvailable) {
                ApiHealthResponse response = ApiHealthResponse.builder()
                        .code("OK")
                        .message("Redis 연결 정상")
                        .data(redisData)
                        .build();
                return ResponseEntity.ok(response);
            } else {
                ApiHealthResponse response = ApiHealthResponse.builder()
                        .code("DOWN")
                        .message("Redis 연결 실패")
                        .data(redisData)
                        .build();
                return ResponseEntity.status(503).body(response);
            }

        } catch (Exception e) {
            log.error("Redis 헬스체크 중 오류 발생", e);

            Map<String, Object> errorData = new HashMap<>();
            errorData.put("service", "redis");
            errorData.put("status", "DOWN");
            errorData.put("timestamp", LocalDateTime.now());
            errorData.put("error", e.getMessage());

            ApiHealthResponse response = ApiHealthResponse.builder()
                    .code("ERROR")
                    .message("Redis 상태 확인 실패")
                    .data(errorData)
                    .build();

            return ResponseEntity.status(500).body(response);
        }
    }

    // 헬스체크 응답 DTO
    @lombok.Builder
    @lombok.Getter
    @lombok.AllArgsConstructor
    public static class ApiHealthResponse {
        private String code;
        private String message;
        private Object data;
    }
}