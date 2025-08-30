package com.smooth.smooth_apigateway.gateway.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.filter.FilterFunctions.addRequestHeader;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.predicate.GatewayRequestPredicates.path;
import static org.springframework.web.servlet.function.RouterFunctions.route;

@Slf4j
@Configuration
public class GatewayRoutingConfig {

    @Value("${gateway.services.user-service.url:http://user-service:8080}")
    private String userServiceUrl;

    @Bean
    public RouterFunction<ServerResponse> gatewayRouterFunction() {

        // 🔓 인증 없이 접근 가능한 경로
        RouterFunction<ServerResponse> authRoutes =
                route()
                        .GET("/api/users/auth/**", HandlerFunctions.http(userServiceUrl))
                        .POST("/api/users/auth/**", HandlerFunctions.http(userServiceUrl))
                        .filter(addRequestHeader("X-Source", "api-gateway"))
                        .filter(addRequestHeader("X-Service", "user-service"))
                        .build();

        // 🔒 인증이 필요한 경로 + 사용자 헤더 추가
        RouterFunction<ServerResponse> protectedRoutes =
                route()
                        .GET("/api/users/**", HandlerFunctions.http(userServiceUrl))
                        .POST("/api/users/**", HandlerFunctions.http(userServiceUrl))
                        .PUT("/api/users/**", HandlerFunctions.http(userServiceUrl))
                        .DELETE("/api/users/**", HandlerFunctions.http(userServiceUrl))
                        .filter(addRequestHeader("X-Source", "api-gateway"))
                        .filter(addRequestHeader("X-Service", "user-service"))
                        .filter((request, next) -> {
                            // 인증된 사용자 정보를 헤더로 추가
                            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                            if (auth != null && auth.isAuthenticated()) {
                                String userId = auth.getPrincipal().toString();
                                log.debug("Gateway - 사용자 헤더 추가: userId={}", userId);

                                // 올바른 헤더 추가 방식
                                return next.handle(
                                        ServerRequest.from(request)
                                                .header("X-User-Id", userId)
                                                .header("X-Authenticated", "true")
                                                .build()
                                );
                            }
                            return next.handle(request);
                        })
                        .build();

        // 📍 라우트들을 합치기
        return authRoutes.and(protectedRoutes);
    }
}