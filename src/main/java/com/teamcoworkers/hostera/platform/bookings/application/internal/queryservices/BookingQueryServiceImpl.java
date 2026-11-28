package com.teamcoworkers.hostera.platform.bookings.application.internal.queryservices;

import com.teamcoworkers.hostera.platform.bookings.application.commandservices.BookingPage;
import com.teamcoworkers.hostera.platform.bookings.application.queries.GetAllBookingsByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.bookings.application.queries.GetBookingByIdQuery;
import com.teamcoworkers.hostera.platform.bookings.application.queryservices.BookingQueryService;
import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Booking;
import com.teamcoworkers.hostera.platform.bookings.domain.repositories.BookingRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class BookingQueryServiceImpl implements BookingQueryService {
    private final BookingRepository bookingRepository;

    public BookingQueryServiceImpl(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @Override
    public BookingPage handle(GetAllBookingsByPropertyIdQuery query) {
        return new BookingPage(bookingRepository.findAllMatching(query.criteria(), query.page(), query.pageSize()),
                bookingRepository.countMatching(query.criteria()));
    }

    @Override
    public Optional<Booking> handle(GetBookingByIdQuery query) {
        return bookingRepository.findById(query.bookingId());
    }
}
