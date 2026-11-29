package com.teamcoworkers.hostera.platform.shared.application.errors;

import org.springframework.http.HttpStatus;

import java.util.Locale;

/**
 * Error that a bounded context returns when it rejects a command or a query. Every context names
 * its errors in an enum that implements this contract, so the REST layer answers all of them the
 * same way: a problem detail whose {@code title} is the {@link #code() code} of the error, and whose
 * {@code detail} is the message of the error in the language of the {@code Accept-Language} header.
 */
public interface ContextError {
    /** @return the name of the enum constant, such as {@code ROOM_HELD_BY_BOOKING} */
    String name();

    /** @return the HTTP status that answers the error */
    HttpStatus status();

    /** @return the stable code of the error, such as {@code RoomHeldByBooking} */
    default String code() {
        var code = new StringBuilder();
        for (var word : name().toLowerCase(Locale.ROOT).split("_"))
            if (!word.isEmpty()) code.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        return code.toString();
    }

    /** @return the key of the message of the error in the {@code messages} bundles, such as {@code RoomError.RoomHeldByBooking} */
    default String messageKey() {
        var type = this instanceof Enum<?> constant ? constant.getDeclaringClass().getSimpleName() : getClass().getSimpleName();
        return type + "." + code();
    }
}
