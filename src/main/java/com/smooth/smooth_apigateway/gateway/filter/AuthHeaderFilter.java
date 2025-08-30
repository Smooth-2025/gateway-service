package com.smooth.smooth_apigateway.gateway.filter;  // 패키지명 정리

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
@Order(2)  // JWT Filter 다음에 실행
public class AuthHeaderFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // 모든 요청에 Gateway 헤더 추가
        HttpServletRequestWrapper wrappedRequest = new HttpServletRequestWrapper(request) {
            @Override
            public String getHeader(String name) {
                // Gateway 기본 헤더 (항상 추가)
                if ("X-Source".equals(name)) {
                    return "api-gateway";
                }
                if ("X-Service".equals(name)) {
                    return getServiceName(getRequestURI());
                }

                // 인증된 사용자 헤더 (기존 로직 유지)
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                if (auth != null && auth.isAuthenticated()) {
                    if ("X-User-Id".equals(name)) {
                        return auth.getPrincipal().toString();
                    }
                    if ("X-Authenticated".equals(name)) {
                        return "true";
                    }
                }

                return super.getHeader(name);
            }
        };

        log.debug("Gateway 헤더 처리: {} {} (인증: {})",
                request.getMethod(),
                request.getRequestURI(),
                SecurityContextHolder.getContext().getAuthentication() != null);

        filterChain.doFilter(wrappedRequest, response);
    }

    // 서비스명 구분 로직
    private String getServiceName(String uri) {
        if (uri.startsWith("/api/users/")) return "user-service";
        // 나중에 다른 서비스 추가할 때 여기에 추가
        // if (uri.startsWith("/api/drivecast/")) return "drivecast-service";
        return "unknown";
    }
}