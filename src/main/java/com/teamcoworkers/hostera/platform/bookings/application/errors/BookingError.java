package com.teamcoworkers.hostera.platform.bookings.application.errors;

import com.teamcoworkers.hostera.platform.shared.application.errors.ContextError;
import org.springframework.http.HttpStatus;

/**
 * Errors of the bookings bounded context.
 * <p>Each error is answered as a problem detail whose {@code title} is the error code, such as
 * {@code ConcurrencyConflict}, and whose {@code detail} is described in English or Spanish.</p>
 */
public enum BookingError implements ContextError {
    INVALID_INPUT(HttpStatus.BAD_REQUEST),
    INVALID_STAY_DATES(HttpStatus.BAD_REQUEST),
    BOOKING_NOT_FOUND(HttpStatus.NOT_FOUND),
    ROOM_NOT_FOUND(HttpStatus.NOT_FOUND),
    ROOM_TYPE_NOT_FOUND(HttpStatus.NOT_FOUND),
    RATE_PLAN_NOT_FOUND(HttpStatus.NOT_FOUND),
    ROOM_NOT_IN_ROOM_TYPE(HttpStatus.BAD_REQUEST),
    INACTIVE_ROOM_TYPE(HttpStatus.CONFLICT),
    INACTIVE_RATE_PLAN(HttpStatus.CONFLICT),
    RATE_PLAN_NOT_FOR_ROOM_TYPE(HttpStatus.BAD_REQUEST),
    OVER_CAPACITY(HttpStatus.BAD_REQUEST),
    ROOM_UNAVAILABLE(HttpStatus.CONFLICT),
    NOT_EDITABLE(HttpStatus.CONFLICT),
    INVALID_STATUS_CHANGE(HttpStatus.CONFLICT),
    CANCELLATION_REASON_REQUIRED(HttpStatus.BAD_REQUEST),
    CANCELLATION_NOTE_REQUIRED(HttpStatus.BAD_REQUEST),
    PAYMENTS_NOT_ACCEPTED(HttpStatus.CONFLICT),
    INVALID_PAYMENT_AMOUNT(HttpStatus.valueOf(422)),
    PAYMENT_EXCEEDS_BALANCE(HttpStatus.valueOf(422)),
    INVALID_PAYMENT_DATE(HttpStatus.BAD_REQUEST),
    IDEMPOTENCY_KEY_REUSED(HttpStatus.CONFLICT),
    IDENTITY_NOT_VERIFIED(HttpStatus.BAD_REQUEST),
    KEY_CARD_REQUIRED(HttpStatus.BAD_REQUEST),
    KEY_CARDS_NOT_ISSUED(HttpStatus.CONFLICT),
    BALANCE_DUE(HttpStatus.CONFLICT),
    CONCURRENCY_CONFLICT(HttpStatus.CONFLICT);

    private final HttpStatus status;

    BookingError(HttpStatus status) {
        this.status = status;
    }

    @Override
    public HttpStatus status() {
        return status;
    }
}
