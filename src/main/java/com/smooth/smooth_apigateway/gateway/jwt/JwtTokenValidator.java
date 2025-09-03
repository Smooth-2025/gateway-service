package com.smooth.smooth_apigateway.gateway.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenValidator {
    private final JwtConfigProperties configProperties;

    private volatile SecretKey secretKey;

    private SecretKey getSecretKey() {
        if (secretKey == null) {
            synchronized (this) {
                if (secretKey == null) {
                    secretKey = Keys.hmacShaKeyFor(configProperties.getSecret().getBytes());
                }
            }
        }
        return secretKey;
    }

    public JwtAuthentication validateToken(String token) {
        final Claims claims = this.verifyAndGetClaims(token);
        if (claims == null) {
            return null;
        }

        Date expirationDate = claims.getExpiration();
        boolean isExpired = expirationDate == null || expirationDate.before(new Date());
        
        if (isExpired) {
            log.warn("JWT 토큰 검증 실패: 만료된 토큰 (만료시간: {})", expirationDate);
            // 만료된 토큰의 경우 null 반환하여 401 에러가 발생하도록 함
            return null;
        }

        String userId = claims.getSubject();
        String email = claims.get("email", String.class);
        String tokenType = claims.get("type", String.class);
        String role = claims.get("role", String.class);

        if (!"access".equals(tokenType)) {
            log.warn("JWT 토큰 검증 실패: 잘못된 토큰 타입 (actual: {}, expected: access)", tokenType);
            return null;
        }

        if (userId == null || userId.trim().isEmpty()) {
            log.warn("JWT 토큰 검증 실패: userId가 없음");
            return null;
        }

        log.debug("JWT 토큰 검증 성공: userId={}, email={}, role={}", userId, email, role);
        UserPrincipal principal = new UserPrincipal(userId, email);
        
        // 토큰 만료까지 남은 시간 계산
        long timeUntilExpiration = expirationDate.getTime() - System.currentTimeMillis();
        principal.setTimeUntilExpiration(timeUntilExpiration);
        
        // 사용자 역할 설정 (토큰에 role이 없으면 기본값 USER 유지)
        if (role != null) {
            principal.setRole(role);
        }
        
        return new JwtAuthentication(principal, token, getGrantedAuthorities("user"));
    }

    private Claims verifyAndGetClaims(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSecretKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            log.warn("JWT 토큰 만료: userId={}, expiredAt={}", e.getClaims().getSubject(), e.getClaims().getExpiration());
            return null;
        } catch (io.jsonwebtoken.security.SignatureException e) {
            log.warn("JWT 서명 검증 실패: 잘못된 서명");
            return null;
        } catch (io.jsonwebtoken.MalformedJwtException e) {
            log.warn("JWT 토큰 형식 오류: {}", e.getMessage());
            return null;
        } catch (io.jsonwebtoken.UnsupportedJwtException e) {
            log.warn("지원되지 않는 JWT 토큰: {}", e.getMessage());
            return null;
        } catch (IllegalArgumentException e) {
            log.warn("JWT 토큰이 비어있음");
            return null;
        } catch (Exception e) {
            log.error("JWT 토큰 검증 중 예상치 못한 오류: {}", e.getMessage());
            return null;
        }
    }

    private List<GrantedAuthority> getGrantedAuthorities(String role) {
        List<GrantedAuthority> authorities = new ArrayList<>();
        if (role != null) {
            authorities.add(new SimpleGrantedAuthority(role));
        }
        return authorities;
    }

    public String getToken(HttpServletRequest request) {
        String authHeader = request.getHeader(configProperties.getHeader());
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }
}