package com.smooth.smooth_apigateway.gateway.filter;

import org.springframework.cloud.gateway.server.mvc.filter.SimpleFilterSupplier;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayFilterSupplier extends SimpleFilterSupplier {
    public GatewayFilterSupplier() {
        // 커스텀 필터 Spring에 등록
        super(GatewayFilterFunction.class);
    }
}