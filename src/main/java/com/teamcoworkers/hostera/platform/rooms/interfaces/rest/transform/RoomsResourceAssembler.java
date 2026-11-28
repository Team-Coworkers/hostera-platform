package com.teamcoworkers.hostera.platform.rooms.interfaces.rest.transform;

import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.DailyRate;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.RatePlan;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.Room;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.RoomType;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.StatusPeriod;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.IncludedServices;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.RoomAvailability;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.DailyRateResource;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.RatePlanResource;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.RoomAvailabilityResource;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.RoomDayStatusResource;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.RoomResource;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.RoomTypeResource;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.StatusPeriodResource;

/** Builds the responses of the rooms context. Enumerated values travel in kebab case, such as {@code out-of-service}. */
public final class RoomsResourceAssembler {
    private RoomsResourceAssembler() {
    }

    public static RoomTypeResource toResource(RoomType roomType) {
        return new RoomTypeResource(roomType.getId(), roomType.getPropertyId(), roomType.getName(), roomType.getCapacity(),
                roomType.getBedConfiguration(), roomType.getBaseNightlyRate().amount(), roomType.getStatus().value());
    }

    public static RoomResource toResource(Room room) {
        return new RoomResource(room.getId(), room.getPropertyId(), room.getNumber(), room.getRoomTypeId(), room.getFloor());
    }

    public static StatusPeriodResource toResource(StatusPeriod statusPeriod) {
        return new StatusPeriodResource(statusPeriod.getId(), statusPeriod.getPropertyId(), statusPeriod.getRoomId(),
                statusPeriod.getStatus().value(), statusPeriod.getStartDate(), statusPeriod.getEndDate(), statusPeriod.getReason());
    }

    public static RoomAvailabilityResource toResource(RoomAvailability availability) {
        var room = availability.room();
        return new RoomAvailabilityResource(room.getId(), room.getNumber(), room.getRoomTypeId(), room.getFloor(),
                availability.days().stream().map(day -> new RoomDayStatusResource(day.date(), day.status().value())).toList());
    }

    public static RatePlanResource toResource(RatePlan ratePlan, String currency) {
        return new RatePlanResource(ratePlan.getId(), ratePlan.getPropertyId(), ratePlan.getName(), currency,
                ratePlan.isRefundable(), ratePlan.getCancellationPolicy(),
                ratePlan.getIncludedServices().stream().map(IncludedServices::value).toList(), ratePlan.getRoomTypeIds(),
                ratePlan.getStatus().value());
    }

    public static DailyRateResource toResource(DailyRate dailyRate) {
        return new DailyRateResource(dailyRate.getId(), dailyRate.getPropertyId(), dailyRate.getRatePlanId(),
                dailyRate.getRoomTypeId(), dailyRate.getDate(), dailyRate.getAmount().amount());
    }
}
