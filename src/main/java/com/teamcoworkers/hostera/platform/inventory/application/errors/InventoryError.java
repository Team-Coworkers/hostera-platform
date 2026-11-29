package com.teamcoworkers.hostera.platform.inventory.application.errors;

import com.teamcoworkers.hostera.platform.shared.application.errors.ContextError;
import org.springframework.http.HttpStatus;

/**
 * Errors of the inventory bounded context.
 * <p>Each error is answered as a problem detail whose {@code title} is the error code, such as
 * {@code InsufficientStock}, and whose {@code detail} is described in English or Spanish.</p>
 */
public enum InventoryError implements ContextError {
    INVALID_INPUT(HttpStatus.BAD_REQUEST),
    INVENTORY_ITEM_NOT_FOUND(HttpStatus.NOT_FOUND),
    STORAGE_LOCATION_NOT_FOUND(HttpStatus.NOT_FOUND),
    SAME_STORAGE_LOCATION(HttpStatus.BAD_REQUEST),
    INVALID_TRANSFER_QUANTITY(HttpStatus.BAD_REQUEST),
    INSUFFICIENT_STOCK(HttpStatus.valueOf(422));

    private final HttpStatus status;

    InventoryError(HttpStatus status) {
        this.status = status;
    }

    @Override
    public HttpStatus status() {
        return status;
    }
}
