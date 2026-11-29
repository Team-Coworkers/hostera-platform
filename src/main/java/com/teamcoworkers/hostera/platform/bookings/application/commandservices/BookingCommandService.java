package com.teamcoworkers.hostera.platform.bookings.application.commandservices;

import com.teamcoworkers.hostera.platform.bookings.application.commands.CreateBookingCommand;
import com.teamcoworkers.hostera.platform.bookings.application.commands.TransitionBookingCommand;
import com.teamcoworkers.hostera.platform.bookings.application.commands.UpdateBookingCommand;
import com.teamcoworkers.hostera.platform.bookings.application.errors.BookingError;
import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Booking;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;

public interface BookingCommandService {
    Result<Booking, BookingError> handle(CreateBookingCommand command);
    Result<Booking, BookingError> handle(UpdateBookingCommand command);
    Result<Booking, BookingError> handle(TransitionBookingCommand command);
}
