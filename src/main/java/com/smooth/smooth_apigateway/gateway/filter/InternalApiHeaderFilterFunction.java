package com.smooth.smooth_apigateway.gateway.filter;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.ServerRequest;

import java.util.function.Function;

@Component
@RequiredArgsConstructor
public class InternalApiHeaderFilterFunction {
    
//    @Value("${internal.api.secret:default-secret}")
//    private final String internalSecret;
    
    public Function<ServerRequest, ServerRequest> addInternalHeader() {
        return request -> {
            ServerRequest.Builder requestBuilder = ServerRequest.from(request);

            // Internal API 인증 헤더
//            requestBuilder.header("X-Internal-Secret", internalSecret);
            
            // Gateway 공통 헤더
            requestBuilder.header("X-Source", "api-gateway");

            return requestBuilder.build();
        };
    }
}