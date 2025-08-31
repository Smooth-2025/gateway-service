package com.smooth.smooth_apigateway.gateway.filter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.ServerRequest;

import java.util.function.Function;

@Component
public class InternalApiHeaderFilterFunction {
    
    private static String internalSecret;
    
    @Value("${internal.api.secret:default-secret}")
    public void setInternalSecret(String secret) {
        InternalApiHeaderFilterFunction.internalSecret = secret;
    }
    
    public static Function<ServerRequest, ServerRequest> addInternalHeader() {
        return request -> {
            ServerRequest.Builder requestBuilder = ServerRequest.from(request);

            // Internal API 인증 헤더
            requestBuilder.header("X-Internal-Secret", internalSecret);
            
            // Gateway 공통 헤더
            requestBuilder.header("X-Source", "api-gateway");

            return requestBuilder.build();
        };
    }
}