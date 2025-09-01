package com.smooth.smooth_apigateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class SmoothApigatewayApplication {

	public static void main(String[] args) {
		SpringApplication.run(SmoothApigatewayApplication.class, args);
	}

}
