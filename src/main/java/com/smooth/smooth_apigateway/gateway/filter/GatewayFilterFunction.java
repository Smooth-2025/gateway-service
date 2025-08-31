package com.smooth.smooth_apigateway.gateway.filter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.server.mvc.common.Shortcut;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.HandlerFilterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.HandlerFilterFunction.ofRequestProcessor;

@Component
public class GatewayFilterFunction {
    
    private static ApplicationContext applicationContext;
    
    @Autowired
    public void setApplicationContext(ApplicationContext context) {
        GatewayFilterFunction.applicationContext = context;
    }
    
    @Shortcut
    public static HandlerFilterFunction<ServerResponse, ServerResponse> addAuthenticationHeader() {
        return ofRequestProcessor(AuthenticationHeaderFilterFunction.addHeader());
    }
    
    @Shortcut
    public static HandlerFilterFunction<ServerResponse, ServerResponse> addInternalApiHeader() {
        InternalApiHeaderFilterFunction filterFunction = applicationContext.getBean(InternalApiHeaderFilterFunction.class);
        return ofRequestProcessor(filterFunction.addInternalHeader());
    }
}