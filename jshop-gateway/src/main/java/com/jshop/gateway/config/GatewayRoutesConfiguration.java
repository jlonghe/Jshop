package com.jshop.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayRoutesConfiguration {

    @Bean
    public RouteLocator jshopRoutes(
            RouteLocatorBuilder builder,
            @Value("${jshop.gateway.user-service-uri:http://localhost:8081}")
            String userServiceUri,
            @Value("${jshop.gateway.auth-service-uri:http://localhost:9090}")
            String authServiceUri) {
        return builder.routes()
                .route("jshop-auth-service", route -> route
                        .path("/api/v1/auth/**")
                        .uri(authServiceUri))
                .route("jshop-user-service", route -> route
                        .path("/api/v1/tenant/**")
                        .uri(userServiceUri))
                .build();
    }
}
