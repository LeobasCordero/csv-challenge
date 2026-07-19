package com.challenge.csv;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Main entry point for the Spring Boot application.
 */
@SpringBootApplication
@EnableAsync
public class CsvChallengeApplication {

    /**
     * Launch Spring Boot application.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(CsvChallengeApplication.class, args);
    }
}
