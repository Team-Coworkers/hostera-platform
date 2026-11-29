package com.teamcoworkers.hostera.platform.rooms.application.internal.commandservices;

import com.teamcoworkers.hostera.platform.rooms.application.commands.CreateRatePlanCommand;
import com.teamcoworkers.hostera.platform.rooms.application.commands.SetDailyRatesCommand;
import com.teamcoworkers.hostera.platform.rooms.application.commands.UpdateRatePlanCommand;
import com.teamcoworkers.hostera.platform.rooms.application.commandservices.RatePlanCommandService;
import com.teamcoworkers.hostera.platform.rooms.application.errors.RateError;
import com.teamcoworkers.hostera.platform.rooms.application.internal.outboundservices.acl.ExternalPropertyService;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.DailyRate;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.RatePlan;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.RoomType;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.NightlyRate;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.DailyRateRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RatePlanRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RoomTypeRepository;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Creates and changes rate plans and sets their daily rates. */
@Service
public class RatePlanCommandServiceImpl implements RatePlanCommandService {
    /** Longest range of nights that one change of daily rates may cover. */
    public static final int MAX_NIGHTS_PER_RANGE = 366;

    private final RatePlanRepository ratePlanRepository;
    private final DailyRateRepository dailyRateRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final ExternalPropertyService externalPropertyService;

    public RatePlanCommandServiceImpl(RatePlanRepository ratePlanRepository, DailyRateRepository dailyRateRepository,
                                      RoomTypeRepository roomTypeRepository, ExternalPropertyService externalPropertyService) {
        this.ratePlanRepository = ratePlanRepository;
        this.dailyRateRepository = dailyRateRepository;
        this.roomTypeRepository = roomTypeRepository;
        this.externalPropertyService = externalPropertyService;
    }

    @Override
    public Result<RatePlan, RateError> handle(CreateRatePlanCommand command) {
        RatePlan ratePlan;
        try {
            ratePlan = new RatePlan(command.propertyId(), command.name(), command.refundable(), command.cancellationPolicy(),
                    command.includedServices(), command.roomTypeIds());
        } catch (IllegalArgumentException exception) {
            return Result.failure(RateError.INVALID_INPUT);
        }
        if (!externalPropertyService.existsProperty(ratePlan.getPropertyId())) return Result.failure(RateError.PROPERTY_NOT_FOUND);
        if (!areRoomTypesOfProperty(ratePlan.getPropertyId(), ratePlan.getRoomTypeIds()))
            return Result.failure(RateError.UNKNOWN_ROOM_TYPE);
        if (ratePlanRepository.existsByPropertyIdAndNameAndIdIsNot(ratePlan.getPropertyId(), ratePlan.getName(), null))
            return Result.failure(RateError.DUPLICATE_RATE_PLAN_NAME);
        return Result.success(ratePlanRepository.save(ratePlan));
    }

    @Override
    public Result<RatePlan, RateError> handle(UpdateRatePlanCommand command) {
        var found = ratePlanRepository.findById(command.ratePlanId());
        if (found.isEmpty()) return Result.failure(RateError.RATE_PLAN_NOT_FOUND);
        var ratePlan = found.get();
        if (!areRoomTypesOfProperty(ratePlan.getPropertyId(), command.roomTypeIds() == null ? List.of() : command.roomTypeIds()))
            return Result.failure(RateError.UNKNOWN_ROOM_TYPE);
        var name = command.name() == null ? "" : command.name().trim();
        if (ratePlanRepository.existsByPropertyIdAndNameAndIdIsNot(ratePlan.getPropertyId(), name, ratePlan.getId()))
            return Result.failure(RateError.DUPLICATE_RATE_PLAN_NAME);
        try {
            ratePlan.updateConditions(command.name(), command.refundable(), command.cancellationPolicy(),
                    command.includedServices(), command.roomTypeIds(), command.status());
        } catch (IllegalArgumentException exception) {
            return Result.failure(RateError.INVALID_INPUT);
        }
        return Result.success(ratePlanRepository.save(ratePlan));
    }

    @Override
    @Transactional
    public Result<List<DailyRate>, RateError> handle(SetDailyRatesCommand command) {
        if (command.startDate() == null || command.endDate() == null) return Result.failure(RateError.INVALID_DATE_RANGE);
        var nights = ChronoUnit.DAYS.between(command.startDate(), command.endDate()) + 1;
        if (nights < 1 || nights > MAX_NIGHTS_PER_RANGE) return Result.failure(RateError.INVALID_DATE_RANGE);
        if (command.amount() != null && command.amount().signum() <= 0) return Result.failure(RateError.INVALID_INPUT);
        var found = ratePlanRepository.findById(command.ratePlanId());
        if (found.isEmpty()) return Result.failure(RateError.RATE_PLAN_NOT_FOUND);
        var ratePlan = found.get();
        if (command.roomTypeId() == null || !areRoomTypesOfProperty(ratePlan.getPropertyId(), List.of(command.roomTypeId())))
            return Result.failure(RateError.UNKNOWN_ROOM_TYPE);
        if (!ratePlan.appliesTo(command.roomTypeId())) return Result.failure(RateError.ROOM_TYPE_NOT_IN_RATE_PLAN);
        var existing = dailyRateRepository.findAllByRatePlanIdAndRoomTypeIdAndPeriod(ratePlan.getId(), command.roomTypeId(),
                command.startDate(), command.endDate()).stream().collect(Collectors.toMap(DailyRate::getDate, Function.identity(), (a, b) -> a));
        var dailyRates = new ArrayList<DailyRate>();
        try {
            for (var date = command.startDate(); !date.isAfter(command.endDate()); date = date.plusDays(1)) {
                var dailyRate = existing.get(date);
                if (command.amount() == null) {
                    if (dailyRate != null) dailyRateRepository.delete(dailyRate);
                    continue;
                }
                var amount = new NightlyRate(command.amount());
                dailyRates.add(dailyRateRepository.save(dailyRate == null
                        ? new DailyRate(ratePlan.getPropertyId(), ratePlan.getId(), command.roomTypeId(), date, amount)
                        : dailyRate.changeAmount(amount)));
            }
        } catch (IllegalArgumentException exception) {
            return Result.failure(RateError.INVALID_INPUT);
        }
        return Result.success(List.copyOf(dailyRates));
    }

    private boolean areRoomTypesOfProperty(Long propertyId, Collection<Long> roomTypeIds) {
        var requested = roomTypeIds.stream().distinct().toList();
        if (requested.isEmpty()) return true;
        var known = roomTypeRepository.findAllByPropertyId(propertyId).stream().map(RoomType::getId).collect(Collectors.toSet());
        return known.containsAll(requested);
    }
}
