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
                    // User Service와 호환되도록 수정
                    secretKey = Keys.hmacShaKeyFor(configProperties.getSecretKey().getBytes());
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

        // 만료 시간 확인
        Date expirationDate = claims.getExpiration();
        if (expirationDate == null || expirationDate.before(new Date())) {
            return null;
        }

        // User Service 토큰 구조에 맞게 수정
        String userId = claims.getSubject();              // sub 필드에서 가져옴
        String tokenType = claims.get("type", String.class);  // type 필드

        if (!"access".equals(tokenType)) {
            return null;
        }

        if (userId == null) {
            return null;
        }

        UserPrincipal principal = new UserPrincipal(userId);
        return new JwtAuthentication(principal, token, getGrantedAuthorities("user"));
    }

    private Claims verifyAndGetClaims(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSecretKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            log.warn("JWT 토큰 검증 실패: {}", e.getMessage());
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