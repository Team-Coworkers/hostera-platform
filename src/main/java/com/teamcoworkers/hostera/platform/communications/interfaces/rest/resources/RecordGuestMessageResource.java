package com.teamcoworkers.hostera.platform.communications.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@Schema(name = "RecordGuestMessageRequest", description = "Message to the guest of the booking, written from a template")
public record RecordGuestMessageResource(
        @NotBlank @Schema(example = "booking-confirmation", allowableValues = {"booking-confirmation", "arrival-reminder"}) String template,
        @Schema(description = "Language of the message; without it, the preferred language of the booking", example = "es",
                allowableValues = {"en", "es"}) String language,
        @Positive @Schema(description = "Staff member who records the message", example = "4") Long recordedBy) {
}
