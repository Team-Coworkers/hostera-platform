package com.teamcoworkers.hostera.platform.bookings.application.commandservices;

import com.teamcoworkers.hostera.platform.bookings.application.commands.RecordPaymentCommand;
import com.teamcoworkers.hostera.platform.bookings.application.errors.BookingError;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;

public interface PaymentCommandService {
    Result<RecordedPayment, BookingError> handle(RecordPaymentCommand command);
}
