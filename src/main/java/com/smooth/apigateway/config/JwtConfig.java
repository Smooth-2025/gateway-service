package com.smooth.apigateway.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;

@Slf4j
@Component
public class JwtConfig {

    private final SecretKey secretKey;

    public JwtConfig(@Value("${jwt.secret:your-very-long-256-bit-secret-key-here-must-be-at-least-32-characters-long}") String secret) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes());
    }

    // JWT 토큰 유효성 검증
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.warn("JWT 토큰이 만료되었습니다: {}", e.getMessage());
            return false;
        } catch (UnsupportedJwtException e) {
            log.warn("지원되지 않는 JWT 토큰입니다: {}", e.getMessage());
            return false;
        } catch (MalformedJwtException e) {
            log.warn("잘못된 형식의 JWT 토큰입니다: {}", e.getMessage());
            return false;
        } catch (SignatureException e) {
            log.warn("JWT 서명이 유효하지 않습니다: {}", e.getMessage());
            return false;
        } catch (IllegalArgumentException e) {
            log.warn("JWT 토큰이 비어있습니다: {}", e.getMessage());
            return false;
        }
    }

    // 토큰에서 사용자 ID 추출
    public Long getUserId(String token) {
        try {
            Claims claims = getClaims(token);
            return Long.valueOf(claims.getSubject());
        } catch (Exception e) {
            log.warn("토큰에서 사용자 ID 추출 실패: {}", e.getMessage());
            return null;
        }
    }

    // 토큰에서 이메일 추출
    public String getEmail(String token) {
        try {
            Claims claims = getClaims(token);
            return claims.get("email", String.class);
        } catch (Exception e) {
            log.warn("토큰에서 이메일 추출 실패: {}", e.getMessage());
            return null;
        }
    }

    // 토큰 타입 확인 (access/refresh)
    public String getTokenType(String token) {
        try {
            Claims claims = getClaims(token);
            return claims.get("type", String.class);
        } catch (Exception e) {
            log.warn("토큰에서 타입 추출 실패: {}", e.getMessage());
            return null;
        }
    }

    // JTI(JWT ID) 추출 - 블랙리스트 확인용
    public String getJti(String token) {
        try {
            Claims claims = getClaims(token);
            return claims.getId();
        } catch (Exception e) {
            log.warn("토큰에서 JTI 추출 실패: {}", e.getMessage());
            return null;
        }
    }

    // Claims 추출 공통 메소드
    private Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // 토큰 만료시간 추출
    public long getExpirationTime(String token) {
        try {
            Claims claims = getClaims(token);
            return claims.getExpiration().getTime();
        } catch (Exception e) {
            log.warn("토큰에서 만료시간 추출 실패: {}", e.getMessage());
            return 0;
        }
    }
}