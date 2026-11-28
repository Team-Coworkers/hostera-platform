package com.teamcoworkers.hostera.platform.shared.application.errors;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ContextErrorTest {
    enum SampleError implements ContextError {
        ROOM_HELD_BY_BOOKING;

        @Override
        public HttpStatus status() {
            return HttpStatus.CONFLICT;
        }
    }

    @Test
    void theCodeAndTheMessageKeyFollowTheNameOfTheError() {
        assertEquals("RoomHeldByBooking", SampleError.ROOM_HELD_BY_BOOKING.code());
        assertEquals("SampleError.RoomHeldByBooking", SampleError.ROOM_HELD_BY_BOOKING.messageKey());
    }
}
