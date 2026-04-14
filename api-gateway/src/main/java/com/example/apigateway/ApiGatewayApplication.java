package com.example.apigateway;

import com.example.apigateway.filter.JwtAuthenticationFilter;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ApiGatewayApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiGatewayApplication.class, args);
	}

	@Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        JwtAuthenticationFilter jwtFilter = new JwtAuthenticationFilter();
        
        return builder.routes()
                .route("user-service", r -> r.path("/user/**", "/auth/**")
                        .filters(f -> f.filter(jwtFilter))
                        .uri("lb://user-service"))
                .route("expense-service", r -> r.path("/expense/**")
                        .filters(f -> f.filter(jwtFilter))
                        .uri("lb://expense-service"))
                .route("analytics-service", r -> r.path("/analytics/**")
                        .filters(f -> f.filter(jwtFilter))
                        .uri("lb://analytics-service"))
                .build();
    }
}
