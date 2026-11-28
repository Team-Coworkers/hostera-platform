package com.teamcoworkers.hostera.platform.shared.interfaces.rest;

import com.teamcoworkers.hostera.platform.shared.application.errors.ContextError;

/**
 * Rejects a request with an error of a bounded context before the controller runs, for example
 * from an interceptor. The global exception handler answers it with the problem detail of the error.
 */
public class ContextErrorException extends RuntimeException {
    private final transient ContextError error;

    public ContextErrorException(ContextError error) {
        super(error.code());
        this.error = error;
    }

    public ContextError error() {
        return error;
    }
}
