package com.smooth.smooth_apigateway.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RequestPredicates.path;
import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class GatewayConfig {

    @Value("${gateway.user-service.url:http://user-service:8080}")
    private String userServiceUrl;

    @Bean
    public RouterFunction<ServerResponse> gatewayRoutes() {
        return route()
                // 유저서비스로 모든 /api/users/** 요청 전달
                .add(route(path("/api/users/**"), HandlerFunctions.http(userServiceUrl)))
                .build();
    }
}