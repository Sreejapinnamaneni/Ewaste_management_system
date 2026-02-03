package com.example.api_gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.disable()) // Let Gateway Global CORS handle it
            .authorizeExchange(exchanges -> exchanges
                .pathMatchers("/api/users/register").permitAll()
                .pathMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**").permitAll() // Explicitly allow OPTIONS
                .anyExchange().permitAll()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtDecoder(jwtDecoder()))
            );

        return http.build();
    }

    @Bean
    public ReactiveJwtDecoder jwtDecoder() {
        // Use Docker service name 'keycloak' instead of 'localhost'
        String issuerUri = "http://keycloak:8080/realms/ewaste-realm";
        return NimbusReactiveJwtDecoder.withIssuerLocation(issuerUri).build();
    }
}