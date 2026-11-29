package com.teamcoworkers.hostera.platform.accesscontrol.application.errors;

import com.teamcoworkers.hostera.platform.shared.application.errors.ContextError;
import org.springframework.http.HttpStatus;

/**
 * Errors of the credentials of the access control bounded context.
 * <p>Each error is answered as a problem detail whose {@code title} is the error code, such as
 * {@code CredentialNotUsable}, and whose {@code detail} is described in English or Spanish.</p>
 */
public enum CredentialError implements ContextError {
    INVALID_INPUT(HttpStatus.BAD_REQUEST),
    CREDENTIAL_NOT_FOUND(HttpStatus.NOT_FOUND),
    STAFF_MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND),
    STAFF_CREDENTIAL_EXISTS(HttpStatus.CONFLICT),
    DUPLICATE_CARD_ID(HttpStatus.CONFLICT),
    CREDENTIAL_NOT_USABLE(HttpStatus.CONFLICT);

    private final HttpStatus status;

    CredentialError(HttpStatus status) {
        this.status = status;
    }

    @Override
    public HttpStatus status() {
        return status;
    }
}
