package com.campuscollab.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Configuration class to enable JPA Auditing
 * This enables @CreatedDate and @LastModifiedDate annotations
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
    // JPA Auditing is now enabled for the application
}

// Made with Bob
