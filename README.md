# 🌐 Smooth API Gateway

> Smooth 마이크로서비스 아키텍처의 중앙 진입점

API Gateway는 모든 클라이언트 요청을 받아 적절한 백엔드 서비스로 라우팅하는 역할을 담당합니다.

## 📋 목차

- [개요](#-개요)
- [주요 기능](#-주요-기능)
- [기술 스택](#️-기술-스택)
- [아키텍처](#️-아키텍처)
- [설치 및 실행](#-설치-및-실행)
- [라우팅 설정](#-라우팅-설정)
- [인증 시스템](#-인증-시스템)
- [환경 설정](#️-환경-설정)
- [API 문서](#-api-문서)
- [모니터링](#-모니터링)
- [배포](#-배포)

## 🎯 개요

Smooth API Gateway는 **Spring Cloud Gateway MVC**를 기반으로 구축된 마이크로서비스 게이트웨이입니다.

### 핵심 역할
- 🔐 **통합 인증**: JWT 토큰 기반 인증 처리
- 🌍 **요청 라우팅**: 클라이언트 요청을 적절한 백엔드 서비스로 전달
- 🛡️ **보안 강화**: CORS, 인증 헤더 관리
- 📊 **로드 밸런싱**: 트래픽 분산 및 관리

## ✨ 주요 기능

### 🔒 인증 & 보안
- JWT Access Token 검증
- 사용자 정보 헤더 주입 (`X-User-Id`, `X-User-Email`, `X-User-Role`)
- CORS 정책 관리
- Role 기반 접근 제어 (USER/ADMIN)

### 🚏 라우팅 & 프록시
- 동적 서비스 라우팅
- 헬스체크 및 로드밸런싱
- 요청/응답 필터링
- 타임아웃 관리

### 📈 모니터링
- Spring Boot Actuator 헬스체크
- 요청 로깅 및 추적
- 에러 핸들링

## 🛠️ 기술 스택

| 카테고리 | 기술 | 버전 |
|----------|------|------|
| **Framework** | Spring Boot | 3.5.4 |
| **Gateway** | Spring Cloud Gateway MVC | 2025.0.0 |
| **Security** | Spring Security + JWT | - |
| **Language** | Java | 21 |
| **Build** | Gradle | 8.14.3 |
| **Container** | Docker | - |

## 🏗️ 아키텍처

```
[Client Apps]
     │
     ▼
┌─────────────────┐
│   API Gateway   │ ← JWT 인증, CORS, 라우팅
│   (Port 8080)   │
└─────────────────┘
     │
     ├── /api/users/auth/**     → User Service (인증 불필요)
     ├── /api/users/**          → User Service (인증 필요)
     ├── /api/driving-analysis/** → Driving Analysis Service
     ├── /api/v1/incident/**    → DriveCast Service  
     ├── /api/pothole/**        → Pothole Service
     └── /api/accident/**       → Accident Service
```

## 🚀 설치 및 실행

### Prerequisites
- Java 21
- Docker & Docker Compose

### 1. 저장소 클론
```
git clone <repository-url>
cd smooth-apigateway
```

### 2. 환경 설정
```
# .env 파일 생성 (JWT_SECRET 필수!)
cp .env.example .env
```

### 3. 로컬 실행
```
# Gradle로 실행
./gradlew bootRun

# Docker로 실행  
docker-compose up -d api-gateway
```

### 4. 헬스체크
```
curl http://localhost:8080/actuator/health
curl http://localhost:8080/test/health
```

## 🚏 라우팅 설정

### 인증 불필요 경로
| 경로 | 대상 서비스 | 설명 |
|------|-------------|------|
| `/api/users/auth/**` | User Service | 로그인, 회원가입 등 |
| `/actuator/**` | Gateway | 헬스체크 |

### 인증 필요 경로
| 경로 | 대상 서비스 | 설명 |
|------|-------------|------|
| `/api/users/**` | User Service | 사용자 프로필, 차량 관리 |
| `/api/driving-analysis/**` | Driving Analysis | 주행 분석 데이터 |
| `/api/v1/incident/**` | DriveCast | 사고 예측 서비스 |
| `/api/pothole/**` | Pothole Service | 포트홀 탐지 |
| `/api/accident/**` | Accident Service | 사고 신고 |

## 🔐 인증 시스템

### JWT 토큰 플로우
```
1. Client → Login Request → User Service
2. User Service → JWT Token → Client  
3. Client → API Request (with Bearer Token) → Gateway
4. Gateway → Token Validation → Continue/Reject
5. Gateway → Add Headers (X-User-*) → Backend Service
```

### 추가되는 헤더
```
X-User-Id: 12345
X-User-Email: user@example.com  
X-User-Role: USER
X-Authenticated: true
X-Source: api-gateway
```

### 토큰 종류
- **Access Token**: 15분 (일반), 60분 (관리자)
- **Refresh Token**: 14일 (일반), 12시간 (관리자)

## ⚙️ 환경 설정

### 필수 환경 변수
```env
# JWT 설정
JWT_SECRET=your-super-secret-jwt-key-256-bits-minimum

# 서비스 URL (기본값: localhost)
USER_SERVICE_URL=http://user-service:8080
DRIVING_ANALYSIS_SERVICE_URL=http://driving-analysis-service:8080
DRIVECAST_SERVICE_URL=http://drivecast-service:8080
POTHOLE_SERVICE_URL=http://pothole-service:8080
ACCIDENT_SERVICE_URL=http://accident-service:8080
```

### CORS 설정
```
# 허용된 오리진
- https://cns-smooth.site
- https://fe-mobile.vercel.app  
- http://localhost:5173 (개발용)
```

## 📚 API 문서

### 헬스체크 엔드포인트
```
GET /actuator/health
GET /test/health
GET /test/auth (인증 테스트)
```

### 인증 테스트
```
# 인증 없이 접근 (403 예상)
curl http://localhost:8080/test/auth

# JWT 토큰으로 접근
curl -H "Authorization: Bearer <token>" \
     http://localhost:8080/test/auth
```

### 에러 응답 형식
```
{
  "success": false,
  "code": 401,
  "message": "인증이 필요합니다.",
  "data": null
}
```

## 📊 모니터링

### 헬스체크 URL
- **기본**: `GET /actuator/health`
- **상세**: `GET /actuator/health/readiness`
- **커스텀**: `GET /test/health`

### 로그 레벨 설정
```
logging:
  level:
    com.smooth.smooth_apigateway: DEBUG
    org.springframework.cloud.gateway: INFO
    org.springframework.security: WARN
```

### 주요 메트릭
- 요청 처리 시간
- 서비스별 응답률
- JWT 토큰 검증 성공/실패율
- 에러율 (4xx, 5xx)

## 🚢 배포

### Docker 이미지 빌드
```
./gradlew build
docker build -t smooth-apigateway .
```

### Docker Compose 실행
```
docker-compose up -d
```

### Kubernetes 배포
```
# Jenkins Pipeline이 자동으로 처리
# GitOps 레포지토리의 매니페스트 업데이트
```

### CI/CD Pipeline
1. **코드 푸시** → GitHub
2. **Jenkins 빌드** → Gradle + Docker
3. **이미지 푸시** → AWS ECR
4. **매니페스트 업데이트** → GitOps 레포
5. **자동 배포** → Kubernetes

## 🔧 개발 가이드

### 새 라우트 추가하기
```
# application.yml
- id: new-service
  uri: ${NEW_SERVICE_URL:http://localhost:8087}
  predicates:
    - Path=/api/new/**
  filters:
    - addAuthenticationHeader  # 인증 필요시
```

### 필터 커스터마이징
```
@Component
public class CustomFilterFunction {
    @Shortcut
    public static HandlerFilterFunction<ServerResponse, ServerResponse> customFilter() {
        return ofRequestProcessor(request -> {
            // 커스텀 로직
            return ServerRequest.from(request)
                .header("X-Custom-Header", "value")
                .build();
        });
    }
}
```

### 테스트 실행
```
# 단위 테스트
./gradlew test

# 통합 테스트  
./gradlew integrationTest

# 전체 테스트
./gradlew check
```

## 🚨 트러블슈팅

### 일반적인 문제들

**1. JWT 토큰 검증 실패**
```
원인: JWT_SECRET 불일치 또는 토큰 만료
해결: 환경변수 확인 및 토큰 재발급
```

**2. CORS 에러**
```
원인: 허용되지 않은 오리진에서 요청
해결: CorsConfig에 도메인 추가
```

**3. 서비스 연결 실패**
```
원인: 백엔드 서비스 URL 또는 포트 오류  
해결: SERVICE_URL 환경변수 확인
```

**4. 헬스체크 실패**
```bash
# 서비스 상태 확인
curl http://localhost:8080/actuator/health
docker logs smooth-api-gateway
```