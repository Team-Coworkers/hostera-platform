package com.teamcoworkers.hostera.platform.bookings.application.queryservices;

import com.teamcoworkers.hostera.platform.bookings.application.commandservices.BookingPage;
import com.teamcoworkers.hostera.platform.bookings.application.queries.GetAllBookingsByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.bookings.application.queries.GetBookingByIdQuery;
import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Booking;

import java.util.Optional;

public interface BookingQueryService {
    BookingPage handle(GetAllBookingsByPropertyIdQuery query);
    Optional<Booking> handle(GetBookingByIdQuery query);
}
