package com.teamcoworkers.hostera.platform.bookings.interfaces.rest.authorization;

import com.teamcoworkers.hostera.platform.bookings.application.errors.BookingError;
import com.teamcoworkers.hostera.platform.bookings.domain.repositories.BookingRepository;
import com.teamcoworkers.hostera.platform.shared.application.errors.ContextError;
import com.teamcoworkers.hostera.platform.shared.infrastructure.authorization.PropertyScopeResolver;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;

/** Resolves the property of the path variable {@code bookingId}. */
@Component
public class BookingsPropertyScopeResolver implements PropertyScopeResolver {
    private final BookingRepository bookingRepository;

    public BookingsPropertyScopeResolver(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @Override
    public Set<String> routeKeys() {
        return Set.of("bookingId");
    }

    @Override
    public Optional<Long> findPropertyId(String routeKey, Long id) {
        return bookingRepository.findById(id).map(booking -> booking.getPropertyId());
    }

    @Override
    public ContextError notFoundError(String routeKey) {
        return BookingError.BOOKING_NOT_FOUND;
    }
}
