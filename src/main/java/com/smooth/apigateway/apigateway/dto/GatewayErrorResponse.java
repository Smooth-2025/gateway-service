package com.smooth.apigateway.apigateway.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class GatewayErrorResponse {
    private boolean success;
    private int code;
    private String message;
    private Object data;

    // 인증 관련 에러들
    public static GatewayErrorResponse unauthorized(String message) {
        return GatewayErrorResponse.builder()
                .success(false)
                .code(401)
                .message(message != null ? message : "인증이 필요합니다.")
                .data(null)
                .build();
    }

    public static GatewayErrorResponse forbidden(String message) {
        return GatewayErrorResponse.builder()
                .success(false)
                .code(403)
                .message(message != null ? message : "접근 권한이 없습니다.")
                .data(null)
                .build();
    }

    public static GatewayErrorResponse badRequest(String message) {
        return GatewayErrorResponse.builder()
                .success(false)
                .code(400)
                .message(message != null ? message : "잘못된 요청입니다.")
                .data(null)
                .build();
    }

    public static GatewayErrorResponse serviceUnavailable(String message) {
        return GatewayErrorResponse.builder()
                .success(false)
                .code(503)
                .message(message != null ? message : "서비스를 일시적으로 사용할 수 없습니다.")
                .data(null)
                .build();
    }

    // JSON 문자열로 변환 (Reactive 환경에서 사용)
    public String toJson() {
        return String.format(
                "{\"success\": %s, \"code\": %d, \"message\": \"%s\", \"data\": %s}",
                success, code,
                message.replace("\"", "\\\""), // 따옴표 이스케이프
                data != null ? "\"" + data + "\"" : "null"
        );
    }
}
