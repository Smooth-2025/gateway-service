package com.smooth.apigateway.apigateway.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Slf4j
@Component
public class JwtConfig {

    private final SecretKey secretKey;

    public JwtConfig(@Value("${jwt.secret:your-very-long-256-bit-secret-key-here-must-be-at-least-32-characters-long}") String secret) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes());
    }

    // 토큰 검증
    public boolean validateToken(String token) {
        try {
            Claims claims = getClaims(token);

            // 1. 기본 토큰 파싱 성공 여부
            if (claims == null) {
                return false;
            }

            // 2. 만료시간 정확한 체크
            Date expirationDate = claims.getExpiration();
            if (expirationDate == null || expirationDate.before(new Date())) {
                log.warn("JWT 토큰이 만료되었습니다");
                return false;
            }

            // 3. 필수 Claims 존재 여부 확인
            String userId = claims.getSubject();
            if (userId == null || userId.trim().isEmpty()) {
                log.warn("JWT 토큰에 사용자 ID가 없습니다");
                return false;
            }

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

    // 토큰에서 사용자 ID 추출 ( null 안전성 강화)
    public Long getUserId(String token) {
        try {
            Claims claims = getClaims(token);
            if (claims == null) {
                return null;
            }

            String subject = claims.getSubject();
            if (subject == null || subject.trim().isEmpty()) {
                log.warn("토큰에서 사용자 ID가 null이거나 비어있습니다");
                return null;
            }

            return Long.valueOf(subject);
        } catch (NumberFormatException e) {
            log.warn("토큰의 사용자 ID 형식이 올바르지 않습니다: {}", e.getMessage());
            return null;
        } catch (Exception e) {
            log.warn("토큰에서 사용자 ID 추출 실패: {}", e.getMessage());
            return null;
        }
    }

    // 토큰에서 이메일 추출 (안전성 강화)
    public String getEmail(String token) {
        try {
            Claims claims = getClaims(token);
            if (claims == null) {
                return null;
            }

            String email = claims.get("email", String.class);
            return email != null ? email : "";
        } catch (Exception e) {
            log.warn("토큰에서 이메일 추출 실패: {}", e.getMessage());
            return "";
        }
    }

    // 토큰 타입 확인 (WeLab 방식과 동일한 로직)
    public String getTokenType(String token) {
        try {
            Claims claims = getClaims(token);
            if (claims == null) {
                return null;
            }

            String type = claims.get("type", String.class);
            // tokenType으로 확인 (호환성)
            if (type == null) {
                type = claims.get("tokenType", String.class);
            }

            return type != null ? type : "access"; // 기본값
        } catch (Exception e) {
            log.warn("토큰에서 타입 추출 실패: {}", e.getMessage());
            return "access";
        }
    }

    // JTI 추출 (블랙리스트용)
    public String getJti(String token) {
        try {
            Claims claims = getClaims(token);
            if (claims == null) {
                return null;
            }

            String jti = claims.getId();
            return jti != null ? jti : generateFallbackJti(token);
        } catch (Exception e) {
            log.warn("토큰에서 JTI 추출 실패: {}", e.getMessage());
            return generateFallbackJti(token);
        }
    }

    // Claims 추출 공통 메소드
    private Claims getClaims(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            log.debug("토큰 파싱 실패: {}", e.getMessage());
            return null; // 예외를 null로 변환
        }
    }

    // JTI 없을 때 대체값 생성
    private String generateFallbackJti(String token) {
        if (token == null || token.length() < 10) {
            return "unknown";
        }
        return token.substring(token.length() - 10);
    }

    // 토큰 만료시간 추출
    public long getExpirationTime(String token) {
        try {
            Claims claims = getClaims(token);
            if (claims == null) {
                return 0;
            }

            Date expiration = claims.getExpiration();
            return expiration != null ? expiration.getTime() : 0;
        } catch (Exception e) {
            log.warn("토큰에서 만료시간 추출 실패: {}", e.getMessage());
            return 0;
        }
    }

    // 토큰의 필수 정보 검증
    public boolean hasValidClaims(String token) {
        try {
            Claims claims = getClaims(token);
            if (claims == null) {
                return false;
            }

            // 필수 필드 확인
            String userId = claims.getSubject();
            String tokenType = getTokenType(token);

            return userId != null && !userId.trim().isEmpty()
                    && tokenType != null && !tokenType.trim().isEmpty();
        } catch (Exception e) {
            log.warn("토큰 필수 정보 검증 실패: {}", e.getMessage());
            return false;
        }
    }
}