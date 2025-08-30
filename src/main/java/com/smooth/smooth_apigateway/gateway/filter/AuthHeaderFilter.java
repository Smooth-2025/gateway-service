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
@Order(2)
public class AuthHeaderFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        HttpServletRequestWrapper wrappedRequest = new HttpServletRequestWrapper(request) {
            @Override
            public String getHeader(String name) {
                if ("X-User-Id".equals(name)) {
                    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                    if (auth != null && auth.isAuthenticated()) {
                        return auth.getPrincipal().toString();
                    }
                }
                if ("X-Source".equals(name)) {
                    return "api-gateway";
                }

                //서비스 구분
                if ("X-Service".equals(name)) {
                    return getServiceName(getRequestURI());
                }

                return super.getHeader(name);
            }
        };

        filterChain.doFilter(wrappedRequest, response);
    }

    // 서비스명 구분 메서드
    private String getServiceName(String uri) {
        if (uri.startsWith("/api/users/") || uri.startsWith("/internal/")) {
            return "user-service";
        }
        return "unknown";
    }
}