package com.template.springboot.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * CORS configuration properties.
 *
 * <p>Configure allowed origins in {@code application.yml}:
 * <pre>
 * cors:
 *   allowed-origins:
 *     - "http://localhost:3000"
 *     - "https://your-frontend.com"
 * </pre>
 */
@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "cors")
public class CorsProperties {

    /**
     * List of allowed origins. Use {@code "*"} only for development.
     * In production, specify explicit origins.
     */
    private List<String> allowedOrigins = List.of("*");
}
