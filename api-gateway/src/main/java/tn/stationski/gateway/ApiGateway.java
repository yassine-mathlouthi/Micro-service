package tn.stationski.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.web.server.WebFilter;

@SpringBootApplication
public class ApiGateway {
    public static void main(String[] args) {
        SpringApplication.run(ApiGateway.class, args);
    }

    @Bean
    WebFilter browserHeaders() {
        return (exchange, chain) -> {
            var headers = exchange.getResponse().getHeaders();
            headers.set("X-Content-Type-Options", "nosniff");
            headers.set("X-Frame-Options", "DENY");
            return chain.filter(exchange);
        };
    }

    @Bean
    RouteLocator routes(RouteLocatorBuilder builder) {
        // LOAD BALANCER : lb:// utilise Eureka pour trouver les instances et Spring Cloud pour en choisir une.
        return builder.routes()
                .route("skiers", r -> r.path("/api/skiers", "/api/skiers/**").uri("lb://skier-service"))
                .route("courses", r -> r.path("/api/courses", "/api/courses/**").uri("lb://course-service"))
                .route("registrations", r -> r.path("/api/registrations", "/api/registrations/**", "/api/demo/**")
                        .uri("lb://registration-service"))
                .route("skier-openapi", r -> r.path("/docs/skiers")
                        .filters(f -> f.setPath("/v3/api-docs")).uri("lb://skier-service"))
                .route("course-openapi", r -> r.path("/docs/courses")
                        .filters(f -> f.setPath("/v3/api-docs")).uri("lb://course-service"))
                .route("registration-openapi", r -> r.path("/docs/registrations")
                        .filters(f -> f.setPath("/v3/api-docs")).uri("lb://registration-service"))
                .build();
    }
}
