package com.teamcoworkers.hostera.platform.bookings.interfaces.acl;

import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Booking;
import com.teamcoworkers.hostera.platform.bookings.domain.repositories.BookingRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/** What other bounded contexts may ask the bookings context. */
@Service
public class BookingsContextFacade {

    private final BookingRepository bookingRepository;

    public BookingsContextFacade(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    /** A booking that holds a room, as other contexts see it. */
    public record RoomHoldSummary(Long bookingId, String bookingCode, Long roomId, LocalDate checkInDate,
                                  LocalDate checkOutDate, boolean checkedIn) {
    }

    /**
     * @return the active bookings of the property with a room assigned that hold it on a night
     * from the {@code from} to the {@code to} date, both included, optionally only for one room
     */
    public List<RoomHoldSummary> fetchRoomHolds(Long propertyId, LocalDate from, LocalDate to, Long roomId) {
        if (propertyId == null || from == null || to == null) return List.of();
        return bookingRepository.findAllByPropertyId(propertyId).stream()
                .filter(booking -> booking.getStatus().isActive() && booking.getRoomId() != null)
                .filter(booking -> roomId == null || roomId.equals(booking.getRoomId()))
                .filter(booking -> !booking.getStay().checkInDate().isAfter(to) && from.isBefore(booking.getStay().checkOutDate()))
                .map(booking -> new RoomHoldSummary(booking.getId(), booking.getCode(), booking.getRoomId(),
                        booking.getStay().checkInDate(), booking.getStay().checkOutDate(), booking.isInHouse()))
                .toList();
    }

    public boolean existsBookingById(Long bookingId) {
        return bookingId != null && bookingRepository.existsById(bookingId);
    }

    /**
     * @return whether the booking belongs to the property, is checked in and holds the given room,
     * that is, whether its guest may receive a key card for that room
     */
    public boolean isGuestInHouse(Long bookingId, Long propertyId, Long roomId) {
        if (bookingId == null || roomId == null) return false;
        return bookingRepository.findById(bookingId)
                .filter(booking -> booking.getPropertyId().equals(propertyId))
                .filter(Booking::isInHouse)
                .filter(booking -> roomId.equals(booking.getRoomId()))
                .isPresent();
    }
}
