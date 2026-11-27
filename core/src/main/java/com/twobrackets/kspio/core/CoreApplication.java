package com.twobrackets.kspio.core;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Spring Boot application entry point for the KSpio Core module.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class CoreApplication {

    /**
     * Application main entry point.
     *
     * @param args command-line arguments
     */
    public static void main(final String[] args) {
        SpringApplication.run(CoreApplication.class, args);
    }
}
