package com.teamcoworkers.hostera.platform.bookings.application.internal.queryservices;

import com.teamcoworkers.hostera.platform.bookings.application.queries.GetAllPaymentsByBookingIdQuery;
import com.teamcoworkers.hostera.platform.bookings.application.queries.GetAllPaymentsByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.bookings.application.queries.GetPaidAmountsByBookingIdsQuery;
import com.teamcoworkers.hostera.platform.bookings.application.queryservices.PaymentQueryService;
import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Payment;
import com.teamcoworkers.hostera.platform.bookings.domain.repositories.PaymentRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class PaymentQueryServiceImpl implements PaymentQueryService {
    private final PaymentRepository paymentRepository;

    public PaymentQueryServiceImpl(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Override
    public List<Payment> handle(GetAllPaymentsByBookingIdQuery query) {
        return paymentRepository.findAllByBookingId(query.bookingId());
    }

    @Override
    public List<Payment> handle(GetAllPaymentsByPropertyIdQuery query) {
        return paymentRepository.findAllByPropertyId(query.propertyId());
    }

    @Override
    public Map<Long, BigDecimal> handle(GetPaidAmountsByBookingIdsQuery query) {
        return paymentRepository.sumAmountsByBookingIds(query.bookingIds());
    }
}
