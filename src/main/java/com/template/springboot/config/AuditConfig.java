package com.template.springboot.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

/**
 * Provides the current auditor (username) for JPA {@code @CreatedBy} /
 * {@code @LastModifiedBy} fields.
 *
 * <p>Falls back to {@code "system"} for unauthenticated or anonymous requests.
 */
@Configuration
public class AuditConfig {

    private static final String SYSTEM_AUDITOR = "system";
    private static final String ANONYMOUS_USER = "anonymousUser";

    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication == null
                    || !authentication.isAuthenticated()
                    || ANONYMOUS_USER.equals(authentication.getPrincipal())) {
                return Optional.of(SYSTEM_AUDITOR);
            }

            Object principal = authentication.getPrincipal();
            if (principal instanceof UserDetails userDetails) {
                return Optional.of(userDetails.getUsername());
            }
            return Optional.of(principal.toString());
        };
    }
}
