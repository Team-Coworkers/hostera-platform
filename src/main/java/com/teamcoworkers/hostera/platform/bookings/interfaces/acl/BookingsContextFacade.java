package com.teamcoworkers.hostera.platform.bookings.interfaces.acl;

import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Booking;
import com.teamcoworkers.hostera.platform.bookings.domain.model.queries.BookingCriteria;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.BookingStatus;
import com.teamcoworkers.hostera.platform.bookings.domain.repositories.BookingRepository;
import com.teamcoworkers.hostera.platform.bookings.domain.repositories.PaymentRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

/** What other bounded contexts may ask the bookings context. */
@Service
public class BookingsContextFacade {
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;

    public BookingsContextFacade(BookingRepository bookingRepository, PaymentRepository paymentRepository) {
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
    }

    /** A booking that holds a room, as other contexts see it. */
    public record RoomHoldSummary(Long bookingId, String bookingCode, Long roomId, LocalDate checkInDate,
                                  LocalDate checkOutDate, boolean checkedIn) {
    }

    /** A booking, as other contexts see it; the status is the value exchanged with the clients, such as {@code checked-in}. */
    public record BookingSummary(Long id, Long propertyId, String code, String status, String guestName, String guestEmail,
                                 String preferredLanguage, Long roomId, LocalDate checkInDate, LocalDate checkOutDate,
                                 BigDecimal totalAmount) {
    }

    /** A payment received for a booking, with the room of the booking. */
    public record PaymentSummary(Long id, Long bookingId, Long roomId, BigDecimal amount, Instant paidAt) {
    }

    /**
     * @return the pending, confirmed and checked-in bookings of the property that hold a room on a
     * night from the {@code from} to the {@code to} date, both included, optionally only for one room
     */
    public List<RoomHoldSummary> fetchRoomHolds(Long propertyId, LocalDate from, LocalDate to, Long roomId) {
        if (propertyId == null || from == null || to == null) return List.of();
        return bookingRepository.findRoomHolds(propertyId, from, to, roomId).stream()
                .map(booking -> new RoomHoldSummary(booking.getId(), booking.getCode(), booking.getRoomId(),
                        booking.getCheckInDate(), booking.getCheckOutDate(), booking.getStatus() == BookingStatus.CHECKED_IN))
                .toList();
    }

    public boolean existsBookingById(Long bookingId) {
        return bookingId != null && bookingRepository.findById(bookingId).isPresent();
    }

    /** @return the booking, as other contexts see it */
    public Optional<BookingSummary> fetchBooking(Long bookingId) {
        return bookingId == null ? Optional.empty() : bookingRepository.findById(bookingId).map(BookingsContextFacade::toSummary);
    }

    /**
     * @return the bookings of the property, with any status, whose stay leaves after the {@code from}
     * date and arrives on or before the {@code to} date, the earliest arrival first
     */
    public List<BookingSummary> fetchBookingsInPeriod(Long propertyId, LocalDate from, LocalDate to) {
        if (propertyId == null || from == null || to == null) return List.of();
        return bookingRepository.findAllMatching(new BookingCriteria(propertyId, null, null, from, to, null), null, Integer.MAX_VALUE)
                .stream().map(BookingsContextFacade::toSummary).toList();
    }

    /** @return the payments of the property received from the {@code from} instant, included, to the {@code to} instant, excluded */
    public List<PaymentSummary> fetchPayments(Long propertyId, Instant from, Instant to) {
        if (propertyId == null || from == null || to == null) return List.of();
        var roomsByBooking = new HashMap<Long, Long>();
        return paymentRepository.findAllByPropertyId(propertyId).stream()
                .filter(payment -> !payment.getPaidAt().isBefore(from) && payment.getPaidAt().isBefore(to))
                .map(payment -> new PaymentSummary(payment.getId(), payment.getBookingId(),
                        roomsByBooking.computeIfAbsent(payment.getBookingId(),
                                bookingId -> bookingRepository.findById(bookingId).map(Booking::getRoomId).orElse(null)),
                        payment.getAmount(), payment.getPaidAt()))
                .toList();
    }

    private static BookingSummary toSummary(Booking booking) {
        return new BookingSummary(booking.getId(), booking.getPropertyId(), booking.getCode(), booking.getStatus().value(),
                booking.getGuest().name(), booking.getGuest().email(), booking.getGuest().preferredLanguage().value(),
                booking.getRoomId(), booking.getCheckInDate(), booking.getCheckOutDate(), booking.getTotalAmount());
    }
}
