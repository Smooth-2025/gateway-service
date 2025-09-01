package com.smooth.smooth_apigateway.gateway.jwt;

import lombok.Getter;
import lombok.Setter;

@Getter
public class UserPrincipal {
    private final String userId;
    private final String email;
    
    @Setter
    private long timeUntilExpiration; // 토큰 만료까지 남은 시간 (ms)
    
    // 기존 코드 호환을 위한 2개 파라미터 생성자
    public UserPrincipal(String userId, String email) {
        this.userId = userId;
        this.email = email;
        this.timeUntilExpiration = 0; // 기본값 (나중에 setter로 설정)
    }
    
    // 토큰 재발급이 필요한지 체크 (3분 = 180초 = 180000ms)
    public boolean needsRefresh() {
        return timeUntilExpiration <= 180000; // 3분 이하
    }
}