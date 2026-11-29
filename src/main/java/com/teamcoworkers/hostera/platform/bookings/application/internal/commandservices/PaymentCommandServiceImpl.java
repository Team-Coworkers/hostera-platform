package com.teamcoworkers.hostera.platform.bookings.application.internal.commandservices;

import com.teamcoworkers.hostera.platform.bookings.application.commands.RecordPaymentCommand;
import com.teamcoworkers.hostera.platform.bookings.application.commandservices.PaymentCommandService;
import com.teamcoworkers.hostera.platform.bookings.application.commandservices.RecordedPayment;
import com.teamcoworkers.hostera.platform.bookings.application.errors.BookingError;
import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Booking;
import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Payment;
import com.teamcoworkers.hostera.platform.bookings.domain.repositories.BookingRepository;
import com.teamcoworkers.hostera.platform.bookings.domain.repositories.PaymentRepository;
import com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices.PropertyClock;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

/**
 * Records the payments of the bookings. A payment never exceeds the balance due, and a request
 * repeated with the same idempotency key returns the payment recorded the first time.
 */
@Service
public class PaymentCommandServiceImpl implements PaymentCommandService {
    /** How far ahead of the platform the clock of the client may run. */
    private static final Duration CLOCK_TOLERANCE = Duration.ofMinutes(5);

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final PropertyClock propertyClock;

    public PaymentCommandServiceImpl(PaymentRepository paymentRepository, BookingRepository bookingRepository, PropertyClock propertyClock) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
        this.propertyClock = propertyClock;
    }

    @Override
    @Transactional
    public Result<RecordedPayment, BookingError> handle(RecordPaymentCommand command) {
        var found = bookingRepository.findById(command.bookingId());
        if (found.isEmpty()) return Result.failure(BookingError.BOOKING_NOT_FOUND);
        var booking = found.get();
        var idempotencyKey = command.idempotencyKey() == null || command.idempotencyKey().isBlank() ? null : command.idempotencyKey().trim();
        // A repeated request returns the payment it recorded the first time, whatever the booking looks like now
        if (idempotencyKey != null) {
            var replay = replay(booking, command, idempotencyKey);
            if (replay.isPresent()) return replay.get();
        }
        if (command.expectedVersion() != null && command.expectedVersion() != booking.getVersion())
            return Result.failure(BookingError.CONCURRENCY_CONFLICT);
        if (!booking.acceptsPayments()) return Result.failure(BookingError.PAYMENTS_NOT_ACCEPTED);
        if (command.amount() == null || command.amount().signum() <= 0 || command.amount().stripTrailingZeros().scale() > 2)
            return Result.failure(BookingError.INVALID_PAYMENT_AMOUNT);
        var paidAt = command.paidAt() == null ? propertyClock.now() : command.paidAt();
        if (paidAt.isAfter(propertyClock.now().plus(CLOCK_TOLERANCE))) return Result.failure(BookingError.INVALID_PAYMENT_DATE);
        var paidAmount = paidAmount(booking.getId());
        if (command.amount().compareTo(booking.balanceDue(paidAmount)) > 0) return Result.failure(BookingError.PAYMENT_EXCEEDS_BALANCE);
        Payment payment;
        try {
            payment = new Payment(booking.getPropertyId(), booking.getId(), command.amount(), command.method(), paidAt,
                    command.reference(), command.recordedBy(), idempotencyKey);
        } catch (IllegalArgumentException exception) {
            return Result.failure(BookingError.INVALID_INPUT);
        }
        Payment saved;
        try {
            saved = paymentRepository.save(payment);
        } catch (DataIntegrityViolationException exception) {
            // Another request with the same key was recorded first
            return idempotencyKey == null ? Result.failure(BookingError.CONCURRENCY_CONFLICT)
                    : replay(booking, command, idempotencyKey).orElse(Result.failure(BookingError.IDEMPOTENCY_KEY_REUSED));
        }
        var savedBooking = bookingRepository.save(booking.acceptPayment());
        var newPaidAmount = paidAmount.add(saved.getAmount());
        return Result.success(new RecordedPayment(saved, savedBooking.balanceDue(newPaidAmount), savedBooking.paymentStatus(newPaidAmount),
                savedBooking.getVersion(), false));
    }

    private Optional<Result<RecordedPayment, BookingError>> replay(Booking booking, RecordPaymentCommand command, String idempotencyKey) {
        var existing = paymentRepository.findByBookingIdAndIdempotencyKey(booking.getId(), idempotencyKey);
        if (existing.isEmpty()) return Optional.empty();
        if (command.amount() == null || !existing.get().matches(booking.getId(), command.amount(), command.method()))
            return Optional.of(Result.failure(BookingError.IDEMPOTENCY_KEY_REUSED));
        var paidAmount = paidAmount(booking.getId());
        return Optional.of(Result.success(new RecordedPayment(existing.get(), booking.balanceDue(paidAmount), booking.paymentStatus(paidAmount),
                booking.getVersion(), true)));
    }

    private BigDecimal paidAmount(Long bookingId) {
        return paymentRepository.sumAmountsByBookingIds(List.of(bookingId)).getOrDefault(bookingId, BigDecimal.ZERO);
    }
}
