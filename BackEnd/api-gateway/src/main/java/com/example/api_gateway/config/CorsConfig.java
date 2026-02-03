package com.example.api_gateway.config;

import org.springframework.context.annotation.Configuration;

@Configuration
public class CorsConfig {
    // This class is intentionally left empty/disabled to allow application.properties 
    // to handle Global CORS configuration for Spring Cloud Gateway.
    // We are avoiding manual CorsWebFilter bean creation to prevent conflicts.
}
