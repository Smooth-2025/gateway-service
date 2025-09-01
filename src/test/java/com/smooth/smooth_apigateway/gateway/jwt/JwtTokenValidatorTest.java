//package com.smooth.smooth_apigateway.gateway.jwt;
//
//import io.jsonwebtoken.Jwts;
//import io.jsonwebtoken.SignatureAlgorithm;
//import io.jsonwebtoken.security.Keys;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import javax.crypto.SecretKey;
//import java.time.LocalDateTime;
//import java.time.ZoneId;
//import java.util.Date;
//
//import static org.assertj.core.api.Assertions.assertThat;
//import static org.mockito.Mockito.when;
//
//@ExtendWith(MockitoExtension.class)
//class JwtTokenValidatorTest {
//
//    @Mock
//    private JwtConfigProperties configProperties;
//
//    @InjectMocks
//    private JwtTokenValidator jwtTokenValidator;
//
//    private final String testSecret = "test-secret-key-for-jwt-validation-that-is-long-enough";
//    private SecretKey secretKey;
//
//    @BeforeEach
//    void setUp() {
//        secretKey = Keys.hmacShaKeyFor(testSecret.getBytes());
//        when(configProperties.getSecret()).thenReturn(testSecret);
//    }
//
//    @Test
//    @DisplayName("유효한 JWT 토큰 검증 성공")
//    void validateToken_ValidToken_ReturnsAuthentication() {
//        // Given
//        String userId = "test-user-123";
//        String email = "test@example.com";
//        String token = createValidToken(userId, email);
//
//        // When
//        JwtAuthentication result = jwtTokenValidator.validateToken(token);
//
//        // Then
//        assertThat(result).isNotNull();
//        assertThat(result.getPrincipal()).isInstanceOf(UserPrincipal.class);
//
//        UserPrincipal principal = (UserPrincipal) result.getPrincipal();
//        assertThat(principal.getUserId()).isEqualTo(userId);
//        assertThat(principal.getEmail()).isEqualTo(email);
//    }
//
//    @Test
//    @DisplayName("만료된 JWT 토큰 검증 실패")
//    void validateToken_ExpiredToken_ReturnsNull() {
//        // Given
//        String userId = "test-user-123";
//        String email = "test@example.com";
//        String expiredToken = createExpiredToken(userId, email);
//
//        // When
//        JwtAuthentication result = jwtTokenValidator.validateToken(expiredToken);
//
//        // Then
//        assertThat(result).isNull();
//    }
//
//    @Test
//    @DisplayName("잘못된 토큰 타입 검증 실패")
//    void validateToken_WrongTokenType_ReturnsNull() {
//        // Given
//        String userId = "test-user-123";
//        String email = "test@example.com";
//        String refreshToken = createTokenWithType(userId, email, "refresh");
//
//        // When
//        JwtAuthentication result = jwtTokenValidator.validateToken(refreshToken);
//
//        // Then
//        assertThat(result).isNull();
//    }
//
//    @Test
//    @DisplayName("잘못된 서명 토큰 검증 실패")
//    void validateToken_InvalidSignature_ReturnsNull() {
//        // Given
//        String invalidToken = "eyJhbGciOiJIUzI1NiJ9.invalid.signature";
//
//        // When
//        JwtAuthentication result = jwtTokenValidator.validateToken(invalidToken);
//
//        // Then
//        assertThat(result).isNull();
//    }
//
//    @Test
//    @DisplayName("userId가 없는 토큰 검증 실패")
//    void validateToken_NoUserId_ReturnsNull() {
//        // Given
//        String tokenWithoutUserId = Jwts.builder()
//                .setSubject(null) // userId 없음
//                .claim("email", "test@example.com")
//                .claim("type", "access")
//                .setIssuedAt(new Date())
//                .setExpiration(Date.from(LocalDateTime.now().plusHours(1).atZone(ZoneId.systemDefault()).toInstant()))
//                .signWith(secretKey, SignatureAlgorithm.HS256)
//                .compact();
//
//        // When
//        JwtAuthentication result = jwtTokenValidator.validateToken(tokenWithoutUserId);
//
//        // Then
//        assertThat(result).isNull();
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
//
//    private String createTokenWithType(String userId, String email, String type) {
//        return Jwts.builder()
//                .setSubject(userId)
//                .claim("email", email)
//                .claim("type", type)
//                .setIssuedAt(new Date())
//                .setExpiration(Date.from(LocalDateTime.now().plusHours(1).atZone(ZoneId.systemDefault()).toInstant()))
//                .signWith(secretKey, SignatureAlgorithm.HS256)
//                .compact();
//    }
//}