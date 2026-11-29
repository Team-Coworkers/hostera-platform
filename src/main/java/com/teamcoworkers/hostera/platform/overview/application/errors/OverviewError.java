package com.teamcoworkers.hostera.platform.overview.application.errors;

import com.teamcoworkers.hostera.platform.shared.application.errors.ContextError;
import org.springframework.http.HttpStatus;

/**
 * Errors of the overview bounded context.
 * <p>Each error is answered as a problem detail whose {@code title} is the error code, such as
 * {@code InvalidPeriod}, and whose {@code detail} is described in English or Spanish.</p>
 */
public enum OverviewError implements ContextError {
    INVALID_INPUT(HttpStatus.BAD_REQUEST),
    INVALID_PERIOD(HttpStatus.BAD_REQUEST),
    PROPERTY_NOT_FOUND(HttpStatus.NOT_FOUND);

    private final HttpStatus status;

    OverviewError(HttpStatus status) {
        this.status = status;
    }

    @Override
    public HttpStatus status() {
        return status;
    }
}
