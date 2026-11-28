package com.teamcoworkers.hostera.platform.bookings.infrastructure.persistence.jpa.assemblers;

import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Booking;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.BookingStatus;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.CancellationReason;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.DocumentType;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.GuestDetails;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.PreferredLanguage;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.RoomCondition;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.StayDetails;
import com.teamcoworkers.hostera.platform.bookings.infrastructure.persistence.jpa.entities.BookingPersistenceEntity;

import java.time.ZoneOffset;

/** Maps bookings between the domain and the JPA persistence model. */
public final class BookingPersistenceAssembler {
    private BookingPersistenceAssembler() {
    }

    public static Booking toDomainFromPersistence(BookingPersistenceEntity entity) {
        var guest = new GuestDetails(entity.getGuestName(), entity.getGuestEmail(), entity.getGuestPhone(),
                entity.getPreferredLanguage() == null ? PreferredLanguage.ES : PreferredLanguage.fromValue(entity.getPreferredLanguage()));
        var stay = new StayDetails(entity.getCheckInDate(), entity.getCheckOutDate(), entity.getGuests(), entity.getRoomTypeId(),
                entity.getRoomId(), entity.getRatePlanId());
        var createdAt = entity.getRequestedAt() != null ? entity.getRequestedAt()
                : entity.getCreatedAt() != null ? entity.getCreatedAt().toInstant()
                : entity.getBookedAt().atStartOfDay().toInstant(ZoneOffset.UTC);
        return Booking.reconstitute(entity.getId(), entity.getPropertyId(), entity.getVersion() == null ? 1 : entity.getVersion(),
                entity.getCode(), BookingStatus.fromValue(entity.getStatus()), guest, stay, entity.getTotalAmount(), entity.getGuestRequest(),
                createdAt, entity.getConfirmedAt(), operator(entity.getConfirmedBy()), entity.getCancelledAt(), operator(entity.getCancelledBy()),
                blank(entity.getCancellationReason()) ? null : CancellationReason.fromValue(entity.getCancellationReason()),
                entity.getCancellationNote(), entity.getNoShowAt(), operator(entity.getNoShowBy()), entity.getCheckedInAt(),
                operator(entity.getCheckedInBy()),
                blank(entity.getGuestDocumentType()) ? null : DocumentType.fromValue(entity.getGuestDocumentType()),
                entity.getGuestDocumentNumber(), entity.getCheckedOutAt(), operator(entity.getCheckedOutBy()),
                blank(entity.getRoomCondition()) ? null : RoomCondition.fromValue(entity.getRoomCondition()), entity.getDepartureNote());
    }

    public static BookingPersistenceEntity toPersistenceFromDomain(Booking booking) {
        var entity = new BookingPersistenceEntity();
        if (booking.getId() != null) entity.setId(booking.getId());
        entity.setPropertyId(booking.getPropertyId());
        entity.setVersion(booking.getVersion());
        entity.setCode(booking.getCode());
        entity.setStatus(booking.getStatus().value());
        entity.setGuestName(booking.getGuest().name());
        entity.setGuestEmail(booking.getGuest().email());
        entity.setGuestPhone(booking.getGuest().phone());
        entity.setPreferredLanguage(booking.getGuest().preferredLanguage().value());
        entity.setCheckInDate(booking.getStay().checkInDate());
        entity.setCheckOutDate(booking.getStay().checkOutDate());
        entity.setGuests(booking.getStay().guests());
        entity.setRoomTypeId(booking.getStay().roomTypeId());
        entity.setRoomId(booking.getStay().roomId());
        entity.setRatePlanId(booking.getStay().ratePlanId());
        entity.setTotalAmount(booking.getTotalAmount());
        entity.setGuestRequest(booking.getGuestRequest());
        entity.setRequestedAt(booking.getCreatedAt());
        entity.setBookedAt(booking.getCreatedAt() == null ? booking.getStay().checkInDate()
                : booking.getCreatedAt().atZone(ZoneOffset.UTC).toLocalDate());
        entity.setConfirmedAt(booking.getConfirmedAt());
        entity.setConfirmedBy(text(booking.getConfirmedBy()));
        entity.setCancelledAt(booking.getCancelledAt());
        entity.setCancelledBy(text(booking.getCancelledBy()));
        entity.setCancellationReason(booking.getCancellationReason() == null ? null : booking.getCancellationReason().value());
        entity.setCancellationNote(booking.getCancellationNote());
        entity.setNoShowAt(booking.getNoShowAt());
        entity.setNoShowBy(text(booking.getNoShowBy()));
        entity.setCheckedInAt(booking.getCheckedInAt());
        entity.setCheckedInBy(text(booking.getCheckedInBy()));
        entity.setGuestDocumentType(booking.getGuestDocumentType() == null ? null : booking.getGuestDocumentType().value());
        entity.setGuestDocumentNumber(booking.getGuestDocumentNumber());
        entity.setCheckedOutAt(booking.getCheckedOutAt());
        entity.setCheckedOutBy(text(booking.getCheckedOutBy()));
        entity.setRoomCondition(booking.getRoomCondition() == null ? null : booking.getRoomCondition().value());
        entity.setDepartureNote(booking.getDepartureNote());
        return entity;
    }

    /** @return the operator id stored as text, or {@code null} for a name of the first releases */
    public static Long operator(String value) {
        if (blank(value)) return null;
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private static String text(Long operator) {
        return operator == null ? null : operator.toString();
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
