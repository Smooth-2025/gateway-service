package com.smooth.apigateway.apigateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {


     // Spring Security 설정 - Spring Cloud Gateway용 (WebFlux)
     // JWT 인증은 별도의 GlobalFilter에서 처리하므로 Spring Security는 비활성화

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(csrf -> csrf.disable())                    // CSRF 비활성화
                .cors(cors -> cors.disable())                    // CORS는 Gateway에서 처리
                .httpBasic(httpBasic -> httpBasic.disable())     // Basic Auth 비활성화
                .formLogin(formLogin -> formLogin.disable())     // Form Login 비활성화
                .authorizeExchange(exchanges -> exchanges
                        .anyExchange().permitAll()               // 모든 요청 허용 (JWT 필터에서 처리)
                )
                .build();
    }
}