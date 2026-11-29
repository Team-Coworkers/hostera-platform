package com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/** A booking with its balance; its version is also sent as the ETag header. */
@Schema(name = "Booking")
public record BookingResource(
        @Schema(example = "1") Long id,
        @Schema(example = "1") Long propertyId,
        @Schema(example = "3") int version,
        @Schema(example = "BKG-1048") String code,
        @Schema(example = "confirmed") String status,
        @Schema(example = "Adriana Torres") String guestName,
        @Schema(example = "adriana.torres@example.com") String guestEmail,
        @Schema(example = "+51 910 100 200") String guestPhone,
        @Schema(example = "es") String preferredLanguage,
        LocalDate checkInDate,
        LocalDate checkOutDate,
        @Schema(example = "2") int guests,
        @Schema(example = "1") Long roomTypeId,
        @Schema(example = "12") Long roomId,
        @Schema(example = "1") Long ratePlanId,
        @Schema(example = "370.00") BigDecimal totalAmount,
        @Schema(example = "100.00") BigDecimal paidAmount,
        @Schema(example = "270.00") BigDecimal balanceDue,
        @Schema(example = "partially-paid") String paymentStatus,
        String guestRequest,
        Instant createdAt,
        Instant confirmedAt,
        Long confirmedBy,
        Instant cancelledAt,
        Long cancelledBy,
        String cancellationReason,
        String cancellationNote,
        Instant noShowAt,
        Long noShowBy,
        Instant checkedInAt,
        Long checkedInBy,
        String guestDocumentType,
        String guestDocumentNumber,
        Instant checkedOutAt,
        Long checkedOutBy,
        String roomCondition,
        String departureNote) {
}
