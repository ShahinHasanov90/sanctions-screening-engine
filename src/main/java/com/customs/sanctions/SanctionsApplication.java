package com.customs.sanctions;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Sanctions Screening Engine - Spring Boot Application.
 *
 * Real-time sanctions list screening engine for trade compliance.
 * Screens importer/exporter names against OFAC SDN, EU sanctions,
 * and UN consolidated lists using fuzzy and phonetic matching.
 */
@SpringBootApplication
public class SanctionsApplication {

    public static void main(String[] args) {
        SpringApplication.run(SanctionsApplication.class, args);
    }
}
