package com.template.springboot.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@Getter
@Setter
@Validated
@Configuration
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /**
     * Base64-encoded secret key for signing JWT tokens (minimum 256 bits).
     * Must be set via environment variable in production.
     */
    @NotBlank(message = "JWT secret must not be blank")
    private String secret;

    /**
     * Access token validity in milliseconds. Default: 15 minutes.
     */
    @Positive
    private long accessTokenExpirationMs = 900_000L;

    /**
     * Refresh token validity in milliseconds. Default: 7 days.
     */
    @Positive
    private long refreshTokenExpirationMs = 604_800_000L;
}
