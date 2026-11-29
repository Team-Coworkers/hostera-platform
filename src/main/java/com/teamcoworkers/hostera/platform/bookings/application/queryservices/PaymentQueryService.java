package com.teamcoworkers.hostera.platform.bookings.application.queryservices;

import com.teamcoworkers.hostera.platform.bookings.application.queries.GetAllPaymentsByBookingIdQuery;
import com.teamcoworkers.hostera.platform.bookings.application.queries.GetAllPaymentsByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.bookings.application.queries.GetPaidAmountsByBookingIdsQuery;
import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Payment;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface PaymentQueryService {
    List<Payment> handle(GetAllPaymentsByBookingIdQuery query);
    List<Payment> handle(GetAllPaymentsByPropertyIdQuery query);
    Map<Long, BigDecimal> handle(GetPaidAmountsByBookingIdsQuery query);
}
