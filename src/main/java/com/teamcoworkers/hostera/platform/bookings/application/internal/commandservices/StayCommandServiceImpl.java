package com.teamcoworkers.hostera.platform.bookings.application.internal.commandservices;

import com.teamcoworkers.hostera.platform.bookings.application.commands.CheckInBookingCommand;
import com.teamcoworkers.hostera.platform.bookings.application.commands.CheckOutBookingCommand;
import com.teamcoworkers.hostera.platform.bookings.application.commandservices.CheckedInStay;
import com.teamcoworkers.hostera.platform.bookings.application.commandservices.CheckedOutStay;
import com.teamcoworkers.hostera.platform.bookings.application.commandservices.StayCommandService;
import com.teamcoworkers.hostera.platform.bookings.application.errors.BookingError;
import com.teamcoworkers.hostera.platform.bookings.application.internal.outboundservices.acl.ExternalGuestKeyCardService;
import com.teamcoworkers.hostera.platform.bookings.application.internal.outboundservices.acl.ExternalRoomService;
import com.teamcoworkers.hostera.platform.bookings.domain.repositories.BookingRepository;
import com.teamcoworkers.hostera.platform.bookings.domain.repositories.PaymentRepository;
import com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices.PropertyClock;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

/**
 * Checks guests in and out. The check-in issues the key cards of the stay, which open the room
 * until the check-out time of the departure day; the check-out ends them and leaves the room for
 * housekeeping, unless the next guest already holds it that night.
 */
@Service
public class StayCommandServiceImpl implements StayCommandService {
    /** Time of the departure day until which the key cards open the room. */
    public static final LocalTime CHECK_OUT_TIME = LocalTime.of(11, 0);

    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final ExternalGuestKeyCardService externalGuestKeyCardService;
    private final ExternalRoomService externalRoomService;
    private final PropertyClock propertyClock;

    public StayCommandServiceImpl(BookingRepository bookingRepository, PaymentRepository paymentRepository,
                                  ExternalGuestKeyCardService externalGuestKeyCardService, ExternalRoomService externalRoomService,
                                  PropertyClock propertyClock) {
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
        this.externalGuestKeyCardService = externalGuestKeyCardService;
        this.externalRoomService = externalRoomService;
        this.propertyClock = propertyClock;
    }

    @Override
    @Transactional
    public Result<CheckedInStay, BookingError> handle(CheckInBookingCommand command) {
        var found = bookingRepository.findById(command.bookingId());
        if (found.isEmpty()) return Result.failure(BookingError.BOOKING_NOT_FOUND);
        var booking = found.get();
        if (command.expectedVersion() != null && command.expectedVersion() != booking.getVersion())
            return Result.failure(BookingError.CONCURRENCY_CONFLICT);
        if (command.operatorId() == null || command.operatorId() <= 0) return Result.failure(BookingError.INVALID_INPUT);
        var today = propertyClock.today();
        if (!booking.canBeCheckedIn(today)) return Result.failure(BookingError.INVALID_STATUS_CHANGE);
        if (!command.documentVerified() || command.documentType() == null || command.documentNumber() == null
                || command.documentNumber().isBlank())
            return Result.failure(BookingError.IDENTITY_NOT_VERIFIED);
        if (command.keyCardIds() == null || command.keyCardIds().isEmpty()) return Result.failure(BookingError.KEY_CARD_REQUIRED);
        var now = propertyClock.now();
        try {
            booking.checkIn(today, command.documentType(), command.documentNumber(), true, now, command.operatorId());
        } catch (IllegalArgumentException exception) {
            return Result.failure(BookingError.INVALID_INPUT);
        }
        // Access control issues every card or none, so a rejected card leaves the booking as it was
        var issue = externalGuestKeyCardService.issueGuestKeyCards(booking, now,
                propertyClock.atLocalTime(booking.getCheckOutDate(), CHECK_OUT_TIME).toInstant(), command.keyCardIds(), command.operatorId());
        if (issue.errorCode() != null) return Result.failure(BookingError.KEY_CARDS_NOT_ISSUED);
        return Result.success(new CheckedInStay(bookingRepository.save(booking), List.copyOf(issue.keyCardIds())));
    }

    @Override
    @Transactional
    public Result<CheckedOutStay, BookingError> handle(CheckOutBookingCommand command) {
        var found = bookingRepository.findById(command.bookingId());
        if (found.isEmpty()) return Result.failure(BookingError.BOOKING_NOT_FOUND);
        var booking = found.get();
        if (command.expectedVersion() != null && command.expectedVersion() != booking.getVersion())
            return Result.failure(BookingError.CONCURRENCY_CONFLICT);
        if (command.operatorId() == null || command.operatorId() <= 0) return Result.failure(BookingError.INVALID_INPUT);
        if (!booking.canBeCheckedOut()) return Result.failure(BookingError.INVALID_STATUS_CHANGE);
        var paid = paymentRepository.sumAmountsByBookingIds(List.of(booking.getId())).getOrDefault(booking.getId(), BigDecimal.ZERO);
        var balanceDue = booking.balanceDue(paid);
        if (balanceDue.signum() > 0) return Result.failure(BookingError.BALANCE_DUE);
        var now = propertyClock.now();
        try {
            booking.checkOut(balanceDue, command.roomCondition(), command.departureNote(), now, command.operatorId());
        } catch (IllegalArgumentException exception) {
            return Result.failure(BookingError.INVALID_INPUT);
        }
        var saved = bookingRepository.save(booking);
        var endedKeyCards = externalGuestKeyCardService.endGuestKeyCards(booking.getId(), now);
        // The room needs cleaning on the departure day, unless the next guest already holds it that night
        var today = propertyClock.today();
        var roomMarkedForCleaning = !bookingRepository.existsRoomHold(booking.getRoomId(), today, today.plusDays(1), booking.getId())
                && externalRoomService.markRoomForCleaning(booking.getRoomId(), today, booking.getCode());
        return Result.success(new CheckedOutStay(saved, endedKeyCards, roomMarkedForCleaning));
    }
}
