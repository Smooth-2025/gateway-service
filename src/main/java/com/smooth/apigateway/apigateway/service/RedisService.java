package com.smooth.apigateway.apigateway.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisService {
    private final RedisTemplate<String, Object> redisTemplate;

    // access token 블랙리스트 확인
    public boolean isAccessTokenBlacklisted(String jti) {
        try {
            return  redisTemplate.hasKey("blacklist:access:" + jti);
        } catch (Exception e) {
            log.warn("Redis 연결 실패 - Access Token 블랙리스트 확인 스킵: JTI={}, Error={}", jti, e.getMessage());

            return false; //redis 장애 시 토큰 허용 ( 가용성 우선 )
        }
    }

    public boolean isRefreshTokenBlacklisted(String jti) {
        try {
            return redisTemplate.hasKey("blacklist:refresh:" + jti);
        } catch (Exception e) {
            log.warn("Redis 연결 실패 - Refresh Token 블랙리스트 확인 스킵: JTI={}, Error={}", jti, e.getMessage());
            return false; // Redis 장애 시 토큰 허용 (가용성 우선)
        }
    }

    // 기존 토큰 블랙리스트 확인 ( 호환성 유지 )
    @Deprecated
    public boolean isTokenBlacklisted(String token) {
        try {
            return  redisTemplate.hasKey("blacklist:" + token);
        } catch (Exception e) {
            log.warn("Redis 연결 실패 - 토큰 블랙리스트 확인 스킵: Error={}", e.getMessage());
            return false;
        }
    }

    // Redis 연결 상태 확인 (헬스체크용)
    public boolean isRedisAvailable() {
        try {
            String testKey = "health_check_gateway_" + System.currentTimeMillis();
            redisTemplate.opsForValue().set(testKey, "test", java.time.Duration.ofSeconds(10));
            String value = (String) redisTemplate.opsForValue().get(testKey);
            redisTemplate.delete(testKey);
            return "test".equals(value);
        } catch (Exception e) {
            log.warn("Redis 연결 상태 확인 실패: {}", e.getMessage());
            return false;
        }
    }
}
