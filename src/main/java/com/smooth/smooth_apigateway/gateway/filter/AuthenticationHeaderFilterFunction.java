package com.smooth.smooth_apigateway.gateway.filter;

import com.smooth.smooth_apigateway.gateway.jwt.UserPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.function.ServerRequest;

import java.util.function.Function;

public class AuthenticationHeaderFilterFunction {
    public static Function<ServerRequest, ServerRequest> addHeader() {
        return request -> {
            ServerRequest.Builder requestBuilder = ServerRequest.from(request);

            // 인증된 사용자 정보를 헤더로 추가
            var authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                Object principal = authentication.getPrincipal();
                if (principal instanceof UserPrincipal userPrincipal) {
                    requestBuilder.header("X-User-Id", userPrincipal.getUserId());
                    requestBuilder.header("X-User-Email", userPrincipal.getEmail() != null ? userPrincipal.getEmail() : "");
                    requestBuilder.header("X-Authenticated", "true");
                }
            }

            // Gateway 공통 헤더
            requestBuilder.header("X-Source", "api-gateway");

            return requestBuilder.build();
        };
    }
}