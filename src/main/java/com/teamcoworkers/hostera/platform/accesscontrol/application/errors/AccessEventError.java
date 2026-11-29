package com.teamcoworkers.hostera.platform.accesscontrol.application.errors;

import com.teamcoworkers.hostera.platform.shared.application.errors.ContextError;
import org.springframework.http.HttpStatus;

/**
 * Errors of the access events of the access control bounded context.
 * <p>Each error is answered as a problem detail whose {@code title} is the error code, such as
 * {@code AccessEventNotFound}, and whose {@code detail} is described in English or Spanish.</p>
 */
public enum AccessEventError implements ContextError {
    INVALID_INPUT(HttpStatus.BAD_REQUEST),
    ACCESS_POINT_NOT_REGISTERED(HttpStatus.FORBIDDEN),
    CREDENTIAL_NOT_FOUND(HttpStatus.NOT_FOUND),
    ACCESS_EVENT_NOT_FOUND(HttpStatus.NOT_FOUND);

    private final HttpStatus status;

    AccessEventError(HttpStatus status) {
        this.status = status;
    }

    @Override
    public HttpStatus status() {
        return status;
    }
}
