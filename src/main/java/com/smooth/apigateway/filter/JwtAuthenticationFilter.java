package com.smooth.apigateway.filter;

import com.smooth.apigateway.config.JwtConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final JwtConfig jwtConfig;

    // JWT 인증이 필요 없는 경로들
    private static final List<String> EXCLUDED_PATHS = List.of(
            "/api/users/auth/login",           // 로그인
            "/api/users/auth/register",        // 회원가입
            "/api/users/auth/send-verification", // 이메일 인증 발송
            "/api/users/auth/verify-email",    // 이메일 인증 확인
            "/api/users/auth/check-email",     // 이메일 중복 체크
            "/api/test"                        // 테스트 API
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // 인증이 필요 없는 경로는 바로 통과
        if (isExcludedPath(path)) {
            log.debug("인증 제외 경로: {}", path);
            return chain.filter(exchange);
        }

        // Authorization 헤더에서 토큰 추출
        String token = getTokenFromRequest(request);

        if (!StringUtils.hasText(token)) {
            log.warn("토큰이 없습니다. 경로: {}", path);
            return handleUnauthorized(exchange.getResponse());
        }

        // 토큰 유효성 검증
        if (!jwtConfig.validateToken(token)) {
            log.warn("유효하지 않은 토큰입니다. 경로: {}", path);
            return handleUnauthorized(exchange.getResponse());
        }

        // 토큰 타입 확인 (access 토큰만 허용)
        String tokenType = jwtConfig.getTokenType(token);
        if (!"access".equals(tokenType)) {
            log.warn("Access 토큰이 아닙니다. 타입: {}, 경로: {}", tokenType, path);
            return handleUnauthorized(exchange.getResponse());
        }

        // 사용자 정보 추출
        Long userId = jwtConfig.getUserId(token);
        String email = jwtConfig.getEmail(token);

        if (userId == null) {
            log.warn("토큰에서 사용자 ID 추출 실패. 경로: {}", path);
            return handleUnauthorized(exchange.getResponse());
        }

        // 사용자 정보를 헤더에 추가 (다운스트림 서비스에서 사용)
        ServerHttpRequest modifiedRequest = request.mutate()
                .header("X-User-Id", userId.toString())
                .header("X-User-Email", email != null ? email : "")
                .build();

        ServerWebExchange modifiedExchange = exchange.mutate()
                .request(modifiedRequest)
                .build();

        log.debug("JWT 인증 성공. 사용자 ID: {}, 경로: {}", userId, path);

        return chain.filter(modifiedExchange);
    }

    private String getTokenFromRequest(ServerHttpRequest request) {
        String bearerToken = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7); // "Bearer " 제거
        }
        return null;
    }

    private boolean isExcludedPath(String path) {
        return EXCLUDED_PATHS.stream()
                .anyMatch(excludedPath -> path.startsWith(excludedPath));
    }

    private Mono<Void> handleUnauthorized(ServerHttpResponse response) {
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add("Content-Type", "application/json;charset=UTF-8");

        String body = "{\"success\": false, \"message\": \"인증이 필요합니다.\", \"data\": null}";
        return response.writeWith(Mono.just(response.bufferFactory().wrap(body.getBytes())));
    }

    @Override
    public int getOrder() {
        return -100; // 다른 필터들보다 먼저 실행
    }
}