package com.trackerapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * TrackerApp - IoT & Health Monitoring Application
 * Main entry point for the Spring Boot application.
 */
@SpringBootApplication
@EnableScheduling
public class TrackerAppApplication {
    public static void main(String[] args) {
        SpringApplication.run(TrackerAppApplication.class, args);
    }
}
