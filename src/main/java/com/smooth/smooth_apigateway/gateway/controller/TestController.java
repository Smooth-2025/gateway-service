package com.smooth.smooth_apigateway.gateway.controller;

import com.smooth.smooth_apigateway.global.common.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/test")
public class TestController {

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Map<String, Object>>> healthCheck() {
        Map<String, Object> status = new HashMap<>();
        status.put("status", "UP");
        status.put("timestamp", System.currentTimeMillis());
        status.put("service", "api-gateway");
        status.put("message", "Gateway is running!");

        return ResponseEntity.ok(
                ApiResponse.success("Gateway Health Check", status)
        );
    }

    @GetMapping("/auth")
    public ResponseEntity<ApiResponse<Map<String, Object>>> authTest() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        Map<String, Object> authInfo = new HashMap<>();
        authInfo.put("authenticated", auth != null && auth.isAuthenticated());

        if (auth != null && auth.isAuthenticated()) {
            authInfo.put("userId", auth.getPrincipal());
            authInfo.put("details", auth.getDetails());
        }

        return ResponseEntity.ok(
                ApiResponse.success("인증 상태 확인", authInfo)
        );
    }
}