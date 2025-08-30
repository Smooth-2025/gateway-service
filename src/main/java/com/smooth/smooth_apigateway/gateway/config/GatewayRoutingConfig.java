package com.smooth.smooth_apigateway.gateway.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RequestPredicates.path;
import static org.springframework.web.servlet.function.RouterFunctions.route;

@Slf4j
@Configuration
public class GatewayRoutingConfig {

    @Value("${gateway.services.user-service.url:http://user-service:8080}")
    private String userServiceUrl;

    @Bean
    public RouterFunction<ServerResponse> gatewayRouterFunction() {
        return route()
                // 외부 API (인증 필요 없음)
                .add(route(path("/api/users/auth/**"),
                        HandlerFunctions.http(userServiceUrl)))

                // 외부 API (인증 필요)
                .add(route(path("/api/users/**"),
                        HandlerFunctions.http(userServiceUrl)))

                // 내부 API (인증 필요 없음)
                .add(route(path("/internal/**"),
                        HandlerFunctions.http(userServiceUrl)))

                .build();
    }
}