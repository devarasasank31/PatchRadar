package com.patchradar;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the PatchRadar analysis engine.
 *
 * <p>PatchRadar is a modular monolith: every feature lives in its own package
 * under {@code com.patchradar} and communicates through services rather than
 * remote calls.</p>
 */
@SpringBootApplication
public class PatchRadarApplication {

    public static void main(String[] args) {
        SpringApplication.run(PatchRadarApplication.class, args);
    }
}
