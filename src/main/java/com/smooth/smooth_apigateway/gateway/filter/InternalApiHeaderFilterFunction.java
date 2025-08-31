package com.smooth.smooth_apigateway.gateway.filter;

import org.springframework.web.servlet.function.ServerRequest;

import java.util.function.Function;

public class InternalApiHeaderFilterFunction {
    
    private static final String INTERNAL_SECRET = "smooth-internal-secret";
    
    public static Function<ServerRequest, ServerRequest> addInternalHeader() {
        return request -> {
            ServerRequest.Builder requestBuilder = ServerRequest.from(request);

            // Internal API 인증 헤더
            requestBuilder.header("X-Internal-Secret", INTERNAL_SECRET);
            
            // Gateway 공통 헤더
            requestBuilder.header("X-Source", "api-gateway");

            return requestBuilder.build();
        };
    }
}