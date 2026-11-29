package com.teamcoworkers.hostera.platform.communications.application.commands;

/**
 * Records a message to the guest of a booking from a template.
 *
 * @param template   {@code booking-confirmation} or {@code arrival-reminder}
 * @param language   {@code en} or {@code es}; {@code null} uses the preferred language of the booking
 * @param recordedBy staff member who records the message, optional
 */
public record RecordGuestMessageCommand(Long bookingId, String template, String language, Long recordedBy) {
}
