package com.teamcoworkers.hostera.platform.shared.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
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

    /** Body of the health check in JSON. */
    public record HealthResource(String status) {
    }

    @GetMapping("/health")
    @Operation(summary = "Check the health of the platform",
            description = "Answers Healthy when the platform reaches its database, and Unhealthy otherwise: as plain text, "
                    + "or as {\"status\": \"Healthy\"} when the request accepts only JSON.")
    public ResponseEntity<?> health(@RequestHeader(value = HttpHeaders.ACCEPT, required = false) String accept) {
        var status = isHealthy() ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;
        var text = status == HttpStatus.OK ? "Healthy" : "Unhealthy";
        if (wantsJson(accept))
            return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON).body(new HealthResource(text));
        return ResponseEntity.status(status).contentType(MediaType.TEXT_PLAIN).body(text);
    }

    /** @return whether the request accepts JSON and not plain text */
    static boolean wantsJson(String accept) {
        if (accept == null || accept.isBlank()) return false;
        var types = MediaType.parseMediaTypes(accept);
        return types.stream().anyMatch(type -> type.isCompatibleWith(MediaType.APPLICATION_JSON) && !type.isWildcardType())
                && types.stream().noneMatch(type -> type.isCompatibleWith(MediaType.TEXT_PLAIN));
    }

    private boolean isHealthy() {
        try (var connection = dataSource.getConnection()) {
            return connection.isValid(TIMEOUT_SECONDS);
        } catch (SQLException exception) {
            return false;
        }
    }
}
