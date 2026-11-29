package com.teamcoworkers.hostera.platform.bookings.application.internal.commandservices;

import com.teamcoworkers.hostera.platform.bookings.application.commands.CreateBookingCommand;
import com.teamcoworkers.hostera.platform.bookings.application.commands.TransitionBookingCommand;
import com.teamcoworkers.hostera.platform.bookings.application.commands.UpdateBookingCommand;
import com.teamcoworkers.hostera.platform.bookings.application.commandservices.BookingCommandService;
import com.teamcoworkers.hostera.platform.bookings.application.errors.BookingError;
import com.teamcoworkers.hostera.platform.bookings.application.internal.outboundservices.acl.ExternalRoomService;
import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Booking;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.CancellationReason;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.StayDetails;
import com.teamcoworkers.hostera.platform.bookings.domain.repositories.BookingRepository;
import com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices.PropertyClock;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Creates, changes and moves bookings along their statuses. A booking can only take a room of its
 * room type, under a rate plan that sells that type, on nights that no other booking and no
 * Blocked or Out of service status holds.
 */
@Service
public class BookingCommandServiceImpl implements BookingCommandService {
    private static final int MAX_CODE_ATTEMPTS = 10;

    private final BookingRepository bookingRepository;
    private final ExternalRoomService externalRoomService;
    private final PropertyClock propertyClock;

    public BookingCommandServiceImpl(BookingRepository bookingRepository, ExternalRoomService externalRoomService, PropertyClock propertyClock) {
        this.bookingRepository = bookingRepository;
        this.externalRoomService = externalRoomService;
        this.propertyClock = propertyClock;
    }

    @Override
    public Result<Booking, BookingError> handle(CreateBookingCommand command) {
        var stay = command.stay();
        var error = validateBookability(command.propertyId(), stay, null);
        if (error.isPresent()) return Result.failure(error.get());
        var totalAmount = externalRoomService.quoteStay(stay.roomTypeId(), stay.ratePlanId(), stay.checkInDate(), stay.checkOutDate());
        if (totalAmount.isEmpty()) return Result.failure(BookingError.ROOM_TYPE_NOT_FOUND);
        // The unique code rejects a code that another request took first; the next attempt takes the following number
        var takenNumber = 0;
        for (var attempt = 1; ; attempt++) {
            var code = Booking.nextCode(command.propertyId(),
                    Math.max(takenNumber, bookingRepository.findLatestCodeNumberByPropertyId(command.propertyId())));
            Booking booking;
            try {
                booking = new Booking(command.propertyId(), code, command.guest(), stay, command.guestRequest(), totalAmount.get(),
                        propertyClock.now(), command.notifyGuest());
            } catch (IllegalArgumentException exception) {
                return Result.failure(BookingError.INVALID_INPUT);
            }
            try {
                return Result.success(bookingRepository.save(booking));
            } catch (DataIntegrityViolationException exception) {
                if (attempt >= MAX_CODE_ATTEMPTS) throw exception;
                takenNumber = Booking.numberOf(code);
            }
        }
    }

    @Override
    public Result<Booking, BookingError> handle(UpdateBookingCommand command) {
        var found = bookingRepository.findById(command.bookingId());
        if (found.isEmpty()) return Result.failure(BookingError.BOOKING_NOT_FOUND);
        var booking = found.get();
        if (command.expectedVersion() != null && command.expectedVersion() != booking.getVersion())
            return Result.failure(BookingError.CONCURRENCY_CONFLICT);
        if (!booking.isEditable()) return Result.failure(BookingError.NOT_EDITABLE);
        var error = validateBookability(booking.getPropertyId(), command.stay(), booking);
        if (error.isPresent()) return Result.failure(error.get());
        var totalAmount = booking.getTotalAmount();
        if (!booking.getStay().hasSamePricingAs(command.stay())) {
            var quote = externalRoomService.quoteStay(command.stay().roomTypeId(), command.stay().ratePlanId(),
                    command.stay().checkInDate(), command.stay().checkOutDate());
            if (quote.isEmpty()) return Result.failure(BookingError.ROOM_TYPE_NOT_FOUND);
            totalAmount = quote.get();
        }
        try {
            booking.update(command.guest(), command.stay(), command.guestRequest(), totalAmount);
        } catch (IllegalArgumentException exception) {
            return Result.failure(BookingError.INVALID_INPUT);
        }
        return Result.success(bookingRepository.save(booking));
    }

    @Override
    public Result<Booking, BookingError> handle(TransitionBookingCommand command) {
        var found = bookingRepository.findById(command.bookingId());
        if (found.isEmpty()) return Result.failure(BookingError.BOOKING_NOT_FOUND);
        var booking = found.get();
        if (command.expectedVersion() != null && command.expectedVersion() != booking.getVersion())
            return Result.failure(BookingError.CONCURRENCY_CONFLICT);
        if (command.operatorId() == null || command.operatorId() <= 0) return Result.failure(BookingError.INVALID_INPUT);
        var today = propertyClock.today();
        if (command.targetStatus() == null || !booking.allowedTransitions(today).contains(command.targetStatus()))
            return Result.failure(BookingError.INVALID_STATUS_CHANGE);
        var now = propertyClock.now();
        switch (command.targetStatus()) {
            case CONFIRMED -> booking.confirm(now, command.operatorId());
            case CANCELLED -> {
                if (command.cancellationReason() == null) return Result.failure(BookingError.CANCELLATION_REASON_REQUIRED);
                if (command.cancellationReason() == CancellationReason.OTHER
                        && (command.cancellationNote() == null || command.cancellationNote().isBlank()))
                    return Result.failure(BookingError.CANCELLATION_NOTE_REQUIRED);
                booking.cancel(command.cancellationReason(), command.cancellationNote(), now, command.operatorId());
            }
            case NO_SHOW -> booking.markNoShow(today, now, command.operatorId());
            case PENDING -> {
                // A restored booking holds its room again, so nobody else may have taken it meanwhile
                if (bookingRepository.existsRoomHold(booking.getRoomId(), booking.getCheckInDate(), booking.getCheckOutDate(), booking.getId())
                        || externalRoomService.isRoomOutOfOrder(booking.getRoomId(), booking.getCheckInDate(), booking.getCheckOutDate()))
                    return Result.failure(BookingError.ROOM_UNAVAILABLE);
                booking.restore(today);
            }
            default -> {
                return Result.failure(BookingError.INVALID_STATUS_CHANGE);
            }
        }
        return Result.success(bookingRepository.save(booking));
    }

    private Optional<BookingError> validateBookability(Long propertyId, StayDetails stay, Booking currentBooking) {
        if (stay == null) return Optional.of(BookingError.INVALID_INPUT);
        var room = externalRoomService.fetchRoom(stay.roomId());
        if (room.isEmpty() || !room.get().propertyId().equals(propertyId)) return Optional.of(BookingError.ROOM_NOT_FOUND);
        var roomType = externalRoomService.fetchRoomType(stay.roomTypeId());
        if (roomType.isEmpty() || !roomType.get().propertyId().equals(propertyId)) return Optional.of(BookingError.ROOM_TYPE_NOT_FOUND);
        if (!roomType.get().active() && (currentBooking == null || !roomType.get().id().equals(currentBooking.getStay().roomTypeId())))
            return Optional.of(BookingError.INACTIVE_ROOM_TYPE);
        if (!room.get().roomTypeId().equals(roomType.get().id())) return Optional.of(BookingError.ROOM_NOT_IN_ROOM_TYPE);
        var ratePlan = externalRoomService.fetchRatePlan(stay.ratePlanId());
        if (ratePlan.isEmpty() || !ratePlan.get().propertyId().equals(propertyId)) return Optional.of(BookingError.RATE_PLAN_NOT_FOUND);
        if (!ratePlan.get().active() && (currentBooking == null || !ratePlan.get().id().equals(currentBooking.getStay().ratePlanId())))
            return Optional.of(BookingError.INACTIVE_RATE_PLAN);
        if (!ratePlan.get().appliesTo(roomType.get().id())) return Optional.of(BookingError.RATE_PLAN_NOT_FOR_ROOM_TYPE);
        if (stay.guests() > roomType.get().capacity()) return Optional.of(BookingError.OVER_CAPACITY);
        if (bookingRepository.existsRoomHold(stay.roomId(), stay.checkInDate(), stay.checkOutDate(), currentBooking == null ? null : currentBooking.getId())
                || externalRoomService.isRoomOutOfOrder(stay.roomId(), stay.checkInDate(), stay.checkOutDate()))
            return Optional.of(BookingError.ROOM_UNAVAILABLE);
        return Optional.empty();
    }

}
