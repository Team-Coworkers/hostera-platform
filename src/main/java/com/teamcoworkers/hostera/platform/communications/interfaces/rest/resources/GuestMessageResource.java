package com.teamcoworkers.hostera.platform.communications.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(name = "GuestMessage", description = "Message to the guest of a booking. It is only recorded: no email is sent.")
public record GuestMessageResource(
        @Schema(example = "1") Long id,
        @Schema(example = "1") Long propertyId,
        @Schema(example = "23") Long bookingId,
        @Schema(example = "BKG-1071") String bookingCode,
        @Schema(example = "booking-confirmation") String template,
        @Schema(example = "es") String language,
        @Schema(example = "email") String channel,
        @Schema(example = "adriana.torres@example.com") String recipient,
        @Schema(example = "Tu reserva BKG-1071 en Cartagena 04 está confirmada") String subject,
        String body,
        @Schema(description = "Always recorded: the platform does not send the message", example = "recorded") String status,
        Instant recordedAt,
        @Schema(example = "4") Long recordedBy) {
}
