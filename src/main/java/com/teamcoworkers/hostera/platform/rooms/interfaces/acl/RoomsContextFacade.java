package com.teamcoworkers.hostera.platform.rooms.interfaces.acl;

import com.teamcoworkers.hostera.platform.rooms.application.commands.SetRoomStatusCommand;
import com.teamcoworkers.hostera.platform.rooms.application.commandservices.StatusPeriodCommandService;
import com.teamcoworkers.hostera.platform.rooms.application.queries.GetRoomAvailabilityByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.rooms.application.queryservices.RoomQueryService;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.DailyRate;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.OperationalStatus;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.DailyRateRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RatePlanRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RoomRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RoomTypeRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.StatusPeriodRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** What other bounded contexts may ask the rooms context. */
@Service
public class RoomsContextFacade {
    private final RoomRepository roomRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final RatePlanRepository ratePlanRepository;
    private final DailyRateRepository dailyRateRepository;
    private final StatusPeriodRepository statusPeriodRepository;
    private final StatusPeriodCommandService statusPeriodCommandService;
    private final RoomQueryService roomQueryService;

    public RoomsContextFacade(RoomRepository roomRepository, RoomTypeRepository roomTypeRepository,
                              RatePlanRepository ratePlanRepository, DailyRateRepository dailyRateRepository,
                              StatusPeriodRepository statusPeriodRepository, StatusPeriodCommandService statusPeriodCommandService,
                              RoomQueryService roomQueryService) {
        this.roomRepository = roomRepository;
        this.roomTypeRepository = roomTypeRepository;
        this.ratePlanRepository = ratePlanRepository;
        this.dailyRateRepository = dailyRateRepository;
        this.statusPeriodRepository = statusPeriodRepository;
        this.statusPeriodCommandService = statusPeriodCommandService;
        this.roomQueryService = roomQueryService;
    }

    /** A room, as other contexts see it. */
    public record RoomSummary(Long id, Long propertyId, String number, Long roomTypeId) {
    }

    /** Status of a room on one day, as the availability calendar shows it, such as {@code occupied}. */
    public record RoomDayStatusSummary(Long roomId, String number, String status) {
    }

    /** A room type, as other contexts see it. */
    public record RoomTypeSummary(Long id, Long propertyId, String name, int capacity, boolean active) {
    }

    /** A rate plan, as other contexts see it; an empty list of room types sells every room type. */
    public record RatePlanSummary(Long id, Long propertyId, String name, boolean active, List<Long> roomTypeIds) {
        public boolean appliesTo(Long roomTypeId) {
            return roomTypeIds.isEmpty() || roomTypeIds.contains(roomTypeId);
        }
    }

    public Optional<RoomSummary> fetchRoom(Long roomId) {
        return roomId == null ? Optional.empty() : roomRepository.findById(roomId)
                .map(room -> new RoomSummary(room.getId(), room.getPropertyId(), room.getNumber(), room.getRoomTypeId()));
    }

    public Optional<RoomTypeSummary> fetchRoomType(Long roomTypeId) {
        return roomTypeId == null ? Optional.empty() : roomTypeRepository.findById(roomTypeId)
                .map(type -> new RoomTypeSummary(type.getId(), type.getPropertyId(), type.getName(), type.getCapacity(), type.isActive()));
    }

    public Optional<RatePlanSummary> fetchRatePlan(Long ratePlanId) {
        return ratePlanId == null ? Optional.empty() : ratePlanRepository.findById(ratePlanId)
                .map(plan -> new RatePlanSummary(plan.getId(), plan.getPropertyId(), plan.getName(), plan.isActive(), plan.getRoomTypeIds()));
    }

    public boolean existsRoomById(Long roomId) {
        return roomId != null && roomRepository.existsById(roomId);
    }

    public boolean isRoomOfProperty(Long roomId, Long propertyId) {
        return fetchRoom(roomId).map(room -> room.propertyId().equals(propertyId)).orElse(false);
    }

    public boolean existsRoomTypeById(Long roomTypeId) {
        return roomTypeId != null && roomTypeRepository.existsById(roomTypeId);
    }

    public boolean existsRatePlanById(Long ratePlanId) {
        return ratePlanId != null && ratePlanRepository.existsById(ratePlanId);
    }

    /**
     * @return the price of the nights from the check-in date until the night before the check-out
     * date: each night costs its daily rate under the plan, or the base nightly rate of the room type
     */
    public Optional<BigDecimal> quoteStay(Long roomTypeId, Long ratePlanId, LocalDate checkInDate, LocalDate checkOutDate) {
        if (roomTypeId == null || ratePlanId == null || checkInDate == null || checkOutDate == null
                || !checkOutDate.isAfter(checkInDate)) return Optional.empty();
        var roomType = roomTypeRepository.findById(roomTypeId);
        if (roomType.isEmpty()) return Optional.empty();
        Map<LocalDate, BigDecimal> dailyRates = dailyRateRepository
                .findAllByRatePlanIdAndRoomTypeIdAndPeriod(ratePlanId, roomTypeId, checkInDate, checkOutDate.minusDays(1)).stream()
                .collect(Collectors.toMap(DailyRate::getDate, rate -> rate.getAmount().amount(), (a, b) -> a));
        var total = BigDecimal.ZERO;
        for (var night = checkInDate; night.isBefore(checkOutDate); night = night.plusDays(1))
            total = total.add(dailyRates.getOrDefault(night, roomType.get().getBaseNightlyRate().amount()));
        return Optional.of(total.setScale(2, RoundingMode.HALF_UP));
    }

    /** @return whether a status period that keeps bookings away covers the room on a night of the range */
    public boolean hasBookingBlockingStatus(Long roomId, LocalDate firstNight, LocalDate lastNight) {
        if (roomId == null || firstNight == null || lastNight == null || lastNight.isBefore(firstNight)) return false;
        return statusPeriodRepository.findAllByRoomIdAndPeriod(roomId, firstNight, lastNight).stream()
                .anyMatch(period -> period.preventsBooking());
    }

    /** @return whether a status period that keeps bookings away covers the room on the date */
    public boolean isRoomBlockedOn(Long roomId, LocalDate date) {
        return hasBookingBlockingStatus(roomId, date, date);
    }

    /**
     * Marks the room as needing cleaning on the date, as housekeeping sees it after a check-out.
     *
     * @return whether the room was marked; it is not when the room has another status that day
     */
    public boolean markRoomForCleaning(Long roomId, LocalDate date, String reason) {
        if (roomId == null || date == null || !statusPeriodRepository.findAllByRoomIdAndPeriod(roomId, date, date).isEmpty())
            return false;
        return statusPeriodCommandService.handle(new SetRoomStatusCommand(roomId, OperationalStatus.NEEDS_CLEANING, date, date,
                reason == null || reason.isBlank() ? "Cleaning after check-out" : reason)).isSuccess();
    }

    /** @return the names of the room types, by id */
    public Map<Long, String> fetchRoomTypeNames(Long propertyId) {
        return roomTypeRepository.findAllByPropertyId(propertyId).stream()
                .collect(Collectors.toMap(type -> type.getId(), type -> type.getName(), (a, b) -> a));
    }

    /** @return the numbers of the rooms of the property, by id */
    public Map<Long, String> fetchRoomNumbers(Long propertyId) {
        return roomRepository.findAllByPropertyId(propertyId).stream()
                .collect(Collectors.toMap(room -> room.getId(), room -> room.getNumber(), (a, b) -> a));
    }

    /** @return the number of rooms of the property */
    public int countRooms(Long propertyId) {
        return roomRepository.findAllByPropertyId(propertyId).size();
    }

    /** @return the ids of the rooms of the property that a status period keeps from being sold on the date */
    public List<Long> fetchRoomIdsOutOfOrder(Long propertyId, LocalDate date) {
        return statusPeriodRepository.findAllByPropertyIdAndPeriod(propertyId, date, date).stream()
                .filter(period -> period.preventsBooking()).map(period -> period.getRoomId()).distinct().toList();
    }

    /** @return the ids of the rooms of the property that need cleaning on the date */
    public List<Long> fetchRoomIdsNeedingCleaning(Long propertyId, LocalDate date) {
        return statusPeriodRepository.findAllByPropertyIdAndPeriod(propertyId, date, date).stream()
                .filter(period -> period.getStatus() == OperationalStatus.NEEDS_CLEANING).map(period -> period.getRoomId())
                .distinct().toList();
    }

    /**
     * @return the status of each room of the property on the date, as the availability calendar shows
     * it: from the booking that holds the room, then from its status period, or else {@code available}
     */
    public List<RoomDayStatusSummary> fetchRoomStatusesOn(Long propertyId, LocalDate date) {
        if (propertyId == null || date == null) return List.of();
        return roomQueryService.handle(new GetRoomAvailabilityByPropertyIdQuery(propertyId, date, null)).stream()
                .map(availability -> new RoomDayStatusSummary(availability.room().getId(), availability.room().getNumber(),
                        availability.days().getFirst().status().value()))
                .toList();
    }
}
