package com.teamcoworkers.hostera.platform.bookings.application.commandservices;

import com.teamcoworkers.hostera.platform.bookings.application.commands.CheckInBookingCommand;
import com.teamcoworkers.hostera.platform.bookings.application.commands.CheckOutBookingCommand;
import com.teamcoworkers.hostera.platform.bookings.application.errors.BookingError;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;

public interface StayCommandService {
    Result<CheckedInStay, BookingError> handle(CheckInBookingCommand command);
    Result<CheckedOutStay, BookingError> handle(CheckOutBookingCommand command);
}
