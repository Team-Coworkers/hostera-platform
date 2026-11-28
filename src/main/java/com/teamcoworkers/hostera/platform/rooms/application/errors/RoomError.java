package com.teamcoworkers.hostera.platform.rooms.application.errors;

import com.teamcoworkers.hostera.platform.shared.application.errors.ContextError;
import org.springframework.http.HttpStatus;

/**
 * Errors of the rooms, room types and status periods of the rooms bounded context.
 * <p>Each error is answered as a problem detail whose {@code title} is the error code, such as
 * {@code RoomHeldByBooking}, and whose {@code detail} is described in English or Spanish.</p>
 */
public enum RoomError implements ContextError {
    INVALID_INPUT(HttpStatus.BAD_REQUEST),
    PROPERTY_NOT_FOUND(HttpStatus.NOT_FOUND),
    ROOM_TYPE_NOT_FOUND(HttpStatus.NOT_FOUND),
    DUPLICATE_ROOM_TYPE_NAME(HttpStatus.CONFLICT),
    ROOM_NOT_FOUND(HttpStatus.NOT_FOUND),
    DUPLICATE_ROOM_NUMBER(HttpStatus.CONFLICT),
    ROOM_TYPE_FROM_ANOTHER_PROPERTY(HttpStatus.BAD_REQUEST),
    INACTIVE_ROOM_TYPE(HttpStatus.CONFLICT),
    ROOM_TYPE_IN_USE(HttpStatus.CONFLICT),
    INVALID_DATE_RANGE(HttpStatus.BAD_REQUEST),
    ROOM_HELD_BY_BOOKING(HttpStatus.CONFLICT);

    private final HttpStatus status;

    RoomError(HttpStatus status) {
        this.status = status;
    }

    @Override
    public HttpStatus status() {
        return status;
    }
}
