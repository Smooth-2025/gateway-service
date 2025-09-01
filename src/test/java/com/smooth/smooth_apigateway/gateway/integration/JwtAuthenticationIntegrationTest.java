//package com.smooth.smooth_apigateway.gateway.integration;
//
//import io.jsonwebtoken.Jwts;
//import io.jsonwebtoken.SignatureAlgorithm;
//import io.jsonwebtoken.security.Keys;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.boot.test.web.client.TestRestTemplate;
//import org.springframework.boot.test.web.server.LocalServerPort;
//import org.springframework.http.HttpEntity;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.HttpMethod;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.test.context.ActiveProfiles;
//
//import javax.crypto.SecretKey;
//import java.time.LocalDateTime;
//import java.time.ZoneId;
//import java.util.Date;
//import java.util.Map;
//
//import static org.assertj.core.api.Assertions.assertThat;
//
//@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
//@ActiveProfiles("test")
//class JwtAuthenticationIntegrationTest {
//
//    @LocalServerPort
//    private int port;
//
//    @Value("${jwt.secret}")
//    private String jwtSecret;
//
//    private TestRestTemplate restTemplate;
//    private SecretKey secretKey;
//    private String baseUrl;
//
//    @BeforeEach
//    void setUp() {
//        restTemplate = new TestRestTemplate();
//        secretKey = Keys.hmacShaKeyFor(jwtSecret.getBytes());
//        baseUrl = "http://localhost:" + port;
//    }
//
//    @Test
//    @DisplayName("JWT 토큰 없이 보호된 엔드포인트 접근 시 403 반환")
//    void accessProtectedEndpoint_WithoutToken_Returns403() {
//        // When
//        ResponseEntity<Map> response = restTemplate.getForEntity(
//                baseUrl + "/test/auth", Map.class);
//
//        // Then
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
//    }
//
//    @Test
//    @DisplayName("유효한 JWT 토큰으로 보호된 엔드포인트 접근 성공")
//    void accessProtectedEndpoint_WithValidToken_ReturnsSuccess() {
//        // Given
//        String token = createValidToken("test-user-123", "test@example.com");
//        HttpHeaders headers = new HttpHeaders();
//        headers.setBearerAuth(token);
//        HttpEntity<String> entity = new HttpEntity<>(headers);
//
//        // When
//        ResponseEntity<Map> response = restTemplate.exchange(
//                baseUrl + "/test/auth", HttpMethod.GET, entity, Map.class);
//
//        // Then
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
//
//        Map<String, Object> body = response.getBody();
//        assertThat(body).isNotNull();
//        assertThat(body.get("success")).isEqualTo(true);
//
//        @SuppressWarnings("unchecked")
//        Map<String, Object> data = (Map<String, Object>) body.get("data");
//        assertThat(data.get("authenticated")).isEqualTo(true);
//    }
//
//    @Test
//    @DisplayName("만료된 JWT 토큰으로 접근 시 403 반환")
//    void accessProtectedEndpoint_WithExpiredToken_Returns403() {
//        // Given
//        String expiredToken = createExpiredToken("test-user-123", "test@example.com");
//        HttpHeaders headers = new HttpHeaders();
//        headers.setBearerAuth(expiredToken);
//        HttpEntity<String> entity = new HttpEntity<>(headers);
//
//        // When
//        ResponseEntity<Map> response = restTemplate.exchange(
//                baseUrl + "/test/auth", HttpMethod.GET, entity, Map.class);
//
//        // Then
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
//    }
//
//    @Test
//    @DisplayName("잘못된 JWT 토큰으로 접근 시 403 반환")
//    void accessProtectedEndpoint_WithInvalidToken_Returns403() {
//        // Given
//        HttpHeaders headers = new HttpHeaders();
//        headers.setBearerAuth("invalid.jwt.token");
//        HttpEntity<String> entity = new HttpEntity<>(headers);
//
//        // When
//        ResponseEntity<Map> response = restTemplate.exchange(
//                baseUrl + "/test/auth", HttpMethod.GET, entity, Map.class);
//
//        // Then
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
//    }
//
//    @Test
//    @DisplayName("공개 엔드포인트는 토큰 없이도 접근 가능")
//    void accessPublicEndpoint_WithoutToken_ReturnsSuccess() {
//        // When
//        ResponseEntity<Map> response = restTemplate.getForEntity(
//                baseUrl + "/test/health", Map.class);
//
//        // Then
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
//
//        Map<String, Object> body = response.getBody();
//        assertThat(body).isNotNull();
//        assertThat(body.get("success")).isEqualTo(true);
//    }
//
//    private String createValidToken(String userId, String email) {
//        return Jwts.builder()
//                .setSubject(userId)
//                .claim("email", email)
//                .claim("type", "access")
//                .setIssuedAt(new Date())
//                .setExpiration(Date.from(LocalDateTime.now().plusHours(1).atZone(ZoneId.systemDefault()).toInstant()))
//                .signWith(secretKey, SignatureAlgorithm.HS256)
//                .compact();
//    }
//
//    private String createExpiredToken(String userId, String email) {
//        return Jwts.builder()
//                .setSubject(userId)
//                .claim("email", email)
//                .claim("type", "access")
//                .setIssuedAt(Date.from(LocalDateTime.now().minusHours(2).atZone(ZoneId.systemDefault()).toInstant()))
//                .setExpiration(Date.from(LocalDateTime.now().minusHours(1).atZone(ZoneId.systemDefault()).toInstant()))
//                .signWith(secretKey, SignatureAlgorithm.HS256)
//                .compact();
//    }
//}