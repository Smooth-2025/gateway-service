package com.smooth.apigateway.apigateway.filter;

import com.smooth.apigateway.apigateway.config.JwtConfig;
import com.smooth.apigateway.apigateway.dto.GatewayErrorResponse;
import com.smooth.apigateway.apigateway.service.RedisService;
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
    private final RedisService redisService;

    // JWT 인증이 필요 없는 경로들
    private static final List<String> EXCLUDED_PATHS = List.of(
            "/api/users/auth/login",           // 로그인
            "/api/users/auth/register",        // 회원가입
            "/api/users/auth/send-verification", // 이메일 인증 발송
            "/api/users/auth/verify-email",    // 이메일 인증 확인
            "/api/users/auth/check-email",     // 이메일 중복 체크
            "/api/users/auth/refresh",         // 토큰 갱신
            "/api/test",                       // 테스트 API
            "/api/health",                     // 헬스체크 API
            "/actuator/health"                 // Spring Actuator 헬스체크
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

        // 단계적 검증 프로세스
        return validateAndProcessToken(exchange, chain, path);
    }

    // 토큰 검증 프로세스
    private Mono<Void> validateAndProcessToken(ServerWebExchange exchange, GatewayFilterChain chain, String path) {
        ServerHttpRequest request = exchange.getRequest();

        // 토큰 추출
        String token = getTokenFromRequest(request);
        if (!StringUtils.hasText(token)) {
            log.warn("토큰이 없습니다. 경로: {}", path);
            return handleError(exchange.getResponse(), GatewayErrorResponse.unauthorized("인증 토큰이 필요합니다."));
        }

        // 기본 토큰 유효성 검증
        if (!jwtConfig.validateToken(token)) {
            log.warn("유효하지 않은 토큰입니다. 경로: {}", path);
            return handleError(exchange.getResponse(), GatewayErrorResponse.unauthorized("유효하지 않은 토큰입니다."));
        }

        //필수 Claims 검증
        if (!jwtConfig.hasValidClaims(token)) {
            log.warn("토큰에 필수 정보가 없습니다. 경로: {}", path);
            return handleError(exchange.getResponse(), GatewayErrorResponse.unauthorized("토큰 정보가 올바르지 않습니다."));
        }

        //토큰 타입 확인
        String tokenType = jwtConfig.getTokenType(token);
        if (!"access".equals(tokenType)) {
            log.warn("Access 토큰이 아닙니다. 타입: {}, 경로: {}", tokenType, path);
            return handleError(exchange.getResponse(), GatewayErrorResponse.unauthorized("Access 토큰이 필요합니다."));
        }

        // Redis 블랙리스트 확인
        String jti = jwtConfig.getJti(token);
        if (StringUtils.hasText(jti) && redisService.isAccessTokenBlacklisted(jti)) {
            log.warn("블랙리스트에 등록된 토큰입니다. JTI: {}, 경로: {}", jti, path);
            return handleError(exchange.getResponse(), GatewayErrorResponse.unauthorized("만료된 토큰입니다."));
        }

        // 사용자 정보 추출 및 검증
        Long userId = jwtConfig.getUserId(token);
        String email = jwtConfig.getEmail(token);

        if (userId == null) {
            log.warn("토큰에서 사용자 ID 추출 실패. 경로: {}", path);
            return handleError(exchange.getResponse(), GatewayErrorResponse.unauthorized("사용자 정보를 확인할 수 없습니다."));
        }

        // 확장된 헤더 정보 추가
        ServerHttpRequest modifiedRequest = request.mutate()
                .header("X-Auth-UserId", userId.toString())           // 헤더명
                .header("X-User-Id", userId.toString())               // 기존 호환성
                .header("X-User-Email", email != null ? email : "")
                .header("X-Client-Device", "WEB")
                .header("X-Client-Address", getClientIpAddress(request))
                .header("X-Gateway-Timestamp", String.valueOf(System.currentTimeMillis())) // 추가 메타데이터
                .build();

        ServerWebExchange modifiedExchange = exchange.mutate()
                .request(modifiedRequest)
                .build();

        log.debug("JWT 인증 성공. 사용자 ID: {}, JTI: {}, 경로: {}", userId, jti, path);

        return chain.filter(modifiedExchange);
    }

    private String getClientIpAddress(ServerHttpRequest request) {
        // X-Forwarded-For 헤더에서 실제 클라이언트 IP 추출
        String xForwardedFor = request.getHeaders().getFirst("X-Forwarded-For");
        if (StringUtils.hasText(xForwardedFor)) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeaders().getFirst("X-Real-IP");
        if (StringUtils.hasText(xRealIp)) {
            return xRealIp;
        }

        // 기본값으로 Remote Address 사용
        return request.getRemoteAddress() != null
                ? request.getRemoteAddress().getAddress().getHostAddress()
                : "unknown";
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

    private Mono<Void> handleError(ServerHttpResponse response, GatewayErrorResponse errorResponse) {
        response.setStatusCode(HttpStatus.valueOf(errorResponse.getCode()));
        response.getHeaders().add("Content-Type", "application/json;charset=UTF-8");

        String body = errorResponse.toJson();
        return response.writeWith(Mono.just(response.bufferFactory().wrap(body.getBytes())));
    }

    @Override
    public int getOrder() {
        return -100; // 다른 필터들보다 먼저 실행
    }
}