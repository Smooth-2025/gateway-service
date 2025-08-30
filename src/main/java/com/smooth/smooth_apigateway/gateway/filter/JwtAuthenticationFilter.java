package com.smooth.smooth_apigateway.gateway.filter;

import com.smooth.smooth_apigateway.gateway.jwt.JwtAuthentication;
import com.smooth.smooth_apigateway.gateway.jwt.JwtTokenValidator;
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
        String token = jwtTokenValidator.getToken(request);

        if (StringUtils.hasText(token)) {
            JwtAuthentication authentication = jwtTokenValidator.validateToken(token);
            if (authentication != null) {
                SecurityContextHolder.getContext().setAuthentication(authentication);
                log.debug("Gateway JWT 인증 성공: userId={}, path={}",
                        authentication.getName(), requestURI);
            }
        }

        filterChain.doFilter(request, response);
    }
}