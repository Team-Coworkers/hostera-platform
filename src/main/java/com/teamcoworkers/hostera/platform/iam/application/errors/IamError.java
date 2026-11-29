package com.teamcoworkers.hostera.platform.iam.application.errors;

import com.teamcoworkers.hostera.platform.shared.application.errors.ContextError;
import org.springframework.http.HttpStatus;

/**
 * Errors of the IAM bounded context.
 * <p>Each error is answered as a problem detail whose {@code title} is the error code, such as
 * {@code AuthenticationRequired}, and whose {@code detail} is described in English or Spanish.</p>
 */
public enum IamError implements ContextError {
    INVALID_INPUT(HttpStatus.BAD_REQUEST),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND),
    USERNAME_ALREADY_TAKEN(HttpStatus.CONFLICT),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED),
    AUTHENTICATION_REQUIRED(HttpStatus.UNAUTHORIZED);

    private final HttpStatus status;

    IamError(HttpStatus status) {
        this.status = status;
    }

    @Override
    public HttpStatus status() {
        return status;
    }
}
