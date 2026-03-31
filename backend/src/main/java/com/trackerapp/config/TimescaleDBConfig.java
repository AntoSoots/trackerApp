package com.trackerapp.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * TimescaleDB (PostgreSQL time-series extension) JPA configuration.
 */
@Configuration
@EnableJpaRepositories(basePackages = "com.trackerapp.repository")
@EnableTransactionManagement
public class TimescaleDBConfig {
    // Connection pooling and datasource are configured via application.yml
    // TimescaleDB hypertables are created via Flyway/Liquibase migrations
}
