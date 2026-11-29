package com.teamcoworkers.hostera.platform.communications.application.errors;

import com.teamcoworkers.hostera.platform.shared.application.errors.ContextError;
import org.springframework.http.HttpStatus;

/**
 * Errors of the communications bounded context.
 * <p>Each error is answered as a problem detail whose {@code title} is the error code, such as
 * {@code TemplateNotApplicable}, and whose {@code detail} is described in English or Spanish.</p>
 */
public enum CommunicationError implements ContextError {
    INVALID_INPUT(HttpStatus.BAD_REQUEST),
    BOOKING_NOT_FOUND(HttpStatus.NOT_FOUND),
    UNKNOWN_TEMPLATE(HttpStatus.BAD_REQUEST),
    UNSUPPORTED_LANGUAGE(HttpStatus.BAD_REQUEST),
    TEMPLATE_NOT_APPLICABLE(HttpStatus.CONFLICT);

    private final HttpStatus status;

    CommunicationError(HttpStatus status) {
        this.status = status;
    }

    @Override
    public HttpStatus status() {
        return status;
    }
}
