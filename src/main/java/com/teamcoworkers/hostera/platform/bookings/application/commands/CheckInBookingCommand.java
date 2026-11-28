package com.teamcoworkers.hostera.platform.bookings.application.commands;

import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.DocumentType;
import java.util.List;

/** Checks in a confirmed booking and issues its key cards. */
public record CheckInBookingCommand(Long bookingId, DocumentType documentType, String documentNumber, boolean documentVerified, List<String> keyCardIds, Long operatorId, Integer expectedVersion) {
}
