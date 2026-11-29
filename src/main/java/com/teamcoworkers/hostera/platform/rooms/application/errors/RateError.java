package com.teamcoworkers.hostera.platform.rooms.application.errors;

import com.teamcoworkers.hostera.platform.shared.application.errors.ContextError;
import org.springframework.http.HttpStatus;

/**
 * Errors of the rate plans and daily rates of the rooms bounded context.
 * <p>Each error is answered as a problem detail whose {@code title} is the error code, such as
 * {@code UnknownRoomType}, and whose {@code detail} is described in English or Spanish.</p>
 */
public enum RateError implements ContextError {
    INVALID_INPUT(HttpStatus.BAD_REQUEST),
    INVALID_DATE_RANGE(HttpStatus.BAD_REQUEST),
    RATE_PLAN_NOT_FOUND(HttpStatus.NOT_FOUND),
    DUPLICATE_RATE_PLAN_NAME(HttpStatus.CONFLICT),
    ROOM_TYPE_NOT_IN_RATE_PLAN(HttpStatus.CONFLICT),
    PROPERTY_NOT_FOUND(HttpStatus.NOT_FOUND),
    UNKNOWN_ROOM_TYPE(HttpStatus.BAD_REQUEST);

    private final HttpStatus status;

    RateError(HttpStatus status) {
        this.status = status;
    }

    @Override
    public HttpStatus status() {
        return status;
    }
}
