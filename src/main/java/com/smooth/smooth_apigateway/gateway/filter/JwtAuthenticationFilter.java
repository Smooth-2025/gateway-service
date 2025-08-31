package com.smooth.smooth_apigateway.gateway.filter;

import com.smooth.smooth_apigateway.gateway.jwt.JwtAuthentication;
import com.smooth.smooth_apigateway.gateway.jwt.JwtTokenValidator;
import com.smooth.smooth_apigateway.gateway.jwt.UserPrincipal;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenValidator jwtTokenValidator;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String requestURI = request.getRequestURI();
        String method = request.getMethod();
        String token = jwtTokenValidator.getToken(request);

        JwtAuthentication authentication = null;
        if (StringUtils.hasText(token)) {
            authentication = jwtTokenValidator.validateToken(token);
            if (authentication != null) {
                SecurityContextHolder.getContext().setAuthentication(authentication);
                log.debug("Gateway JWT 인증 성공: userId={}, method={}, path={}",
                        authentication.getName(), method, requestURI);
            } else {
                log.debug("Gateway JWT 인증 실패: method={}, path={}", method, requestURI);
            }
        } else {
            log.debug("JWT 토큰 없음: method={}, path={}", method, requestURI);
        }

        filterChain.doFilter(request, response);

        // 응답에 토큰 재발급 필요 헤더 추가
        if (authentication != null) {
            Object principal = authentication.getPrincipal();
            if (principal instanceof UserPrincipal userPrincipal) {
                if (userPrincipal.needsRefresh()) {
                    response.setHeader("X-Token-Refresh-Needed", "true");
                    log.debug("토큰 재발급 필요 헤더 추가: userId={}, timeUntilExpiration={}ms", 
                            userPrincipal.getUserId(), userPrincipal.getTimeUntilExpiration());
                }
            }
        }
    }
}