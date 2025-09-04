package com.smooth.smooth_apigateway.gateway.filter;

import com.smooth.smooth_apigateway.gateway.jwt.UserPrincipal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.function.ServerRequest;

import java.util.function.Function;

@Slf4j

public class AuthenticationHeaderFilterFunction {
    public static Function<ServerRequest, ServerRequest> addHeader() {
        return request -> {
            ServerRequest.Builder requestBuilder = ServerRequest.from(request);

            log.debug("Gateway addHeader - Processing request: {} {}", request.method(), request.path());

            // 인증된 사용자 정보를 헤더로 추가
            var authentication = SecurityContextHolder.getContext().getAuthentication();
            log.debug("Gateway addHeader - Authentication: {}", authentication);
            
            if (authentication != null && authentication.isAuthenticated()) {
                Object principal = authentication.getPrincipal();
                log.debug("Gateway addHeader - Principal type: {}", principal.getClass().getSimpleName());
                log.debug("Gateway addHeader - Principal: {}", principal);
                
                if (principal instanceof UserPrincipal userPrincipal) {
                    String userId = userPrincipal.getUserId();
                    String email = userPrincipal.getEmail() != null ? userPrincipal.getEmail() : "";
                    String role = userPrincipal.getRole() != null ? userPrincipal.getRole() : "USER";
                    
                    log.debug("Gateway addHeader - Adding headers: X-User-Id={}, X-User-Email={}, X-User-Role={}", userId, email, role);
                    
                    requestBuilder.header("X-User-Id", userId);
                    requestBuilder.header("X-User-Email", email);
                    requestBuilder.header("X-User-Role", role);
                    requestBuilder.header("X-Authenticated", "true");
                } else {
                    log.warn("Gateway addHeader - Principal is not UserPrincipal: {}", principal.getClass().getName());
                    requestBuilder.header("X-Authenticated", "false");
                }
            } else {
                log.warn("Gateway addHeader - No authentication or not authenticated");
                requestBuilder.header("X-Authenticated", "false");
            }

            // Gateway 공통 헤더
            requestBuilder.header("X-Source", "api-gateway");

            return requestBuilder.build();
        };
    }
}