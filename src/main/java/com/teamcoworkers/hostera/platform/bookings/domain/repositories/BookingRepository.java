package com.teamcoworkers.hostera.platform.bookings.domain.repositories;

import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Booking;
import com.teamcoworkers.hostera.platform.bookings.domain.model.queries.BookingCriteria;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Domain repository of {@link Booking} aggregates. */
public interface BookingRepository {
    Optional<Booking> findById(Long id);
    /** @return the matching bookings by check-in date and code; one page when the page is given (from 1) */
    List<Booking> findAllMatching(BookingCriteria criteria, Integer page, int pageSize);
    long countMatching(BookingCriteria criteria);
    int findLatestCodeNumberByPropertyId(Long propertyId);
    /** @return whether another booking that holds its room keeps the room on a night from the check-in to the night before the check-out */
    boolean existsRoomHold(Long roomId, LocalDate checkInDate, LocalDate checkOutDate, Long excludedBookingId);
    /** @return the bookings that hold a room of the property on a night from the {@code from} to the {@code to} date */
    List<Booking> findRoomHolds(Long propertyId, LocalDate from, LocalDate to, Long roomId);
    Booking save(Booking booking);
    long count();
}
