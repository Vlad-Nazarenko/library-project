package com.library.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayRoutesConfig {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("auth", r -> r.path("/api/auth/**").uri("http://auth-service:8081"))
                .route("book", r -> r.path("/api/books/**").uri("http://book-service:8082"))
                .route("order", r -> r.path("/api/orders/**").uri("http://order-service:8083"))
                .route("admin", r -> r.path("/api/admin/**").uri("http://admin-service:8084"))
                .route("notify", r -> r.path("/api/notify/**").uri("http://notification-service:8085"))
                .build();
    }
}
