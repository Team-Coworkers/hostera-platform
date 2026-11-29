package com.teamcoworkers.hostera.platform.shared.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.SQLException;

/**
 * Health check of the platform, outside {@code /api/v1} and without a bearer token, used by the
 * health check of the hosting service.
 */
@RestController
@Tag(name = "Health", description = "Availability of the platform")
public class HealthController {
    private static final int TIMEOUT_SECONDS = 3;

    private final DataSource dataSource;

    public HealthController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping(value = "/health", produces = {MediaType.TEXT_PLAIN_VALUE, MediaType.APPLICATION_JSON_VALUE})
    @Operation(summary = "Check the health of the platform", description = "Answers Healthy when the platform reaches its database, and Unhealthy otherwise.")
    public ResponseEntity<String> health() {
        try (var connection = dataSource.getConnection()) {
            if (connection.isValid(TIMEOUT_SECONDS)) return ResponseEntity.ok("Healthy");
        } catch (SQLException exception) {
            // Reported below as unhealthy
        }
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body("Unhealthy");
    }
}
