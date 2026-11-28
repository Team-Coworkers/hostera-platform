package com.teamcoworkers.hostera.platform.bookings.interfaces.rest.transform;

import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Booking;
import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Payment;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.GuestDetails;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.PreferredLanguage;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.StayDetails;
import com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources.BookingResource;
import com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources.CreateBookingResource;
import com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources.PaymentResource;
import com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources.UpdateBookingResource;

import java.math.BigDecimal;

/** Builds the responses of the bookings context and reads its requests. */
public final class BookingsResourceAssembler {
    private BookingsResourceAssembler() {
    }

    public static BookingResource toResource(Booking booking, BigDecimal paidAmount) {
        var guest = booking.getGuest();
        var stay = booking.getStay();
        return new BookingResource(booking.getId(), booking.getPropertyId(), booking.getVersion(), booking.getCode(),
                booking.getStatus().value(), guest.name(), guest.email(), guest.phone(), guest.preferredLanguage().value(),
                stay.checkInDate(), stay.checkOutDate(), stay.guests(), stay.roomTypeId(), stay.roomId(), stay.ratePlanId(),
                booking.getTotalAmount(), paidAmount, booking.balanceDue(paidAmount), booking.paymentStatus(paidAmount).value(),
                booking.getGuestRequest(), booking.getCreatedAt(), booking.getConfirmedAt(), booking.getConfirmedBy(),
                booking.getCancelledAt(), booking.getCancelledBy(),
                booking.getCancellationReason() == null ? null : booking.getCancellationReason().value(), booking.getCancellationNote(),
                booking.getNoShowAt(), booking.getNoShowBy(), booking.getCheckedInAt(), booking.getCheckedInBy(),
                booking.getGuestDocumentType() == null ? null : booking.getGuestDocumentType().value(), booking.getGuestDocumentNumber(),
                booking.getCheckedOutAt(), booking.getCheckedOutBy(),
                booking.getRoomCondition() == null ? null : booking.getRoomCondition().value(), booking.getDepartureNote());
    }

    public static PaymentResource toResource(Payment payment) {
        return new PaymentResource(payment.getId(), payment.getPropertyId(), payment.getBookingId(), payment.getAmount(),
                payment.getMethod().value(), payment.getPaidAt(), payment.getReference(), payment.getRecordedBy());
    }

    public static GuestDetails toGuest(CreateBookingResource resource) {
        return new GuestDetails(resource.guestName(), resource.guestEmail(), resource.guestPhone(), PreferredLanguage.fromValue(resource.preferredLanguage()));
    }

    public static GuestDetails toGuest(UpdateBookingResource resource) {
        return new GuestDetails(resource.guestName(), resource.guestEmail(), resource.guestPhone(), PreferredLanguage.fromValue(resource.preferredLanguage()));
    }

    /** @return the stay, or {@code null} when its dates are not a valid stay, which the service reports */
    public static StayDetails toStay(java.time.LocalDate checkInDate, java.time.LocalDate checkOutDate, Integer guests,
                                     Long roomTypeId, Long roomId, Long ratePlanId) {
        if (!StayDetails.areValidDates(checkInDate, checkOutDate)) return null;
        return new StayDetails(checkInDate, checkOutDate, guests, roomTypeId, roomId, ratePlanId);
    }
}
