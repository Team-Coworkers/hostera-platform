package com.teamcoworkers.hostera.platform.bookings.interfaces.rest;

import com.teamcoworkers.hostera.platform.bookings.application.errors.BookingError;
import com.teamcoworkers.hostera.platform.bookings.application.queries.GetPaidAmountsByBookingIdsQuery;
import com.teamcoworkers.hostera.platform.bookings.application.queryservices.PaymentQueryService;
import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Booking;
import com.teamcoworkers.hostera.platform.bookings.interfaces.rest.resources.BookingResource;
import com.teamcoworkers.hostera.platform.bookings.interfaces.rest.transform.BookingETag;
import com.teamcoworkers.hostera.platform.bookings.interfaces.rest.transform.BookingsResourceAssembler;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import com.teamcoworkers.hostera.platform.shared.interfaces.rest.transform.ProblemDetails;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Function;

/** Answers the requests about one booking: with its ETag on success, or with the problem detail of the error. */
@Component
public class BookingResponses {
    private final PaymentQueryService paymentQueryService;

    public BookingResponses(PaymentQueryService paymentQueryService) {
        this.paymentQueryService = paymentQueryService;
    }

    public BookingResource toResource(Booking booking) {
        var paid = paymentQueryService.handle(new GetPaidAmountsByBookingIdsQuery(List.of(booking.getId())))
                .getOrDefault(booking.getId(), BigDecimal.ZERO);
        return BookingsResourceAssembler.toResource(booking, paid);
    }

    public <T> ResponseEntity<?> respond(Result<T, BookingError> result, Function<T, Booking> bookingOf,
                                         Function<T, Object> toBody, HttpStatus status) {
        return switch (result) {
            case Result.Success<T, BookingError>(var value) -> ResponseEntity.status(status)
                    .header(HttpHeaders.ETAG, BookingETag.toETag(bookingOf.apply(value).getVersion()))
                    .body(toBody.apply(value));
            case Result.Failure<T, BookingError>(var error) -> ProblemDetails.toResponse(error);
        };
    }
}
