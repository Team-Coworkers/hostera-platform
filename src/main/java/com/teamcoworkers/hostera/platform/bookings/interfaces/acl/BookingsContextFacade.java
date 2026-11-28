package com.teamcoworkers.hostera.platform.bookings.interfaces.acl;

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
     * @return the pending, confirmed and checked-in bookings of the property that hold a room on a
     * night from the {@code from} to the {@code to} date, both included, optionally only for one room
     */
    public List<RoomHoldSummary> fetchRoomHolds(Long propertyId, LocalDate from, LocalDate to, Long roomId) {
        if (propertyId == null || from == null || to == null) return List.of();
        return bookingRepository.findRoomHolds(propertyId, from, to, roomId).stream()
                .map(booking -> new RoomHoldSummary(booking.getId(), booking.getCode(), booking.getRoomId(),
                        booking.getCheckInDate(), booking.getCheckOutDate(),
                        booking.getStatus() == com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.BookingStatus.CHECKED_IN))
                .toList();
    }

    public boolean existsBookingById(Long bookingId) {
        return bookingId != null && bookingRepository.findById(bookingId).isPresent();
    }
}
