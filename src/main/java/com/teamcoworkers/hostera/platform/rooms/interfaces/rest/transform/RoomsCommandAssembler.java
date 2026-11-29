package com.teamcoworkers.hostera.platform.rooms.interfaces.rest.transform;

import com.teamcoworkers.hostera.platform.rooms.application.commands.CreateRatePlanCommand;
import com.teamcoworkers.hostera.platform.rooms.application.commands.CreateRoomCommand;
import com.teamcoworkers.hostera.platform.rooms.application.commands.CreateRoomTypeCommand;
import com.teamcoworkers.hostera.platform.rooms.application.commands.SetDailyRatesCommand;
import com.teamcoworkers.hostera.platform.rooms.application.commands.SetRoomStatusCommand;
import com.teamcoworkers.hostera.platform.rooms.application.commands.UpdateRatePlanCommand;
import com.teamcoworkers.hostera.platform.rooms.application.commands.UpdateRoomCommand;
import com.teamcoworkers.hostera.platform.rooms.application.commands.UpdateRoomTypeCommand;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.ActivationStatus;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.IncludedServices;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.OperationalStatus;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.CreateRatePlanResource;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.CreateRoomResource;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.CreateRoomTypeResource;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.SetDailyRatesResource;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.SetRoomStatusResource;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.UpdateRatePlanResource;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.UpdateRoomResource;
import com.teamcoworkers.hostera.platform.rooms.interfaces.rest.resources.UpdateRoomTypeResource;

import java.util.List;

/**
 * Translates the requests of the rooms context into commands. An unknown enumerated value throws
 * {@link IllegalArgumentException}, which the platform answers as {@code InvalidInput}.
 */
public final class RoomsCommandAssembler {
    /** Status that clears the operational status of the days of the range. */
    public static final String AVAILABLE_STATUS = "available";

    private RoomsCommandAssembler() {
    }

    public static CreateRoomTypeCommand toCommand(Long propertyId, CreateRoomTypeResource resource) {
        return new CreateRoomTypeCommand(propertyId, resource.name(), resource.capacity(), resource.bedConfiguration(), resource.baseNightlyRate());
    }

    public static UpdateRoomTypeCommand toCommand(Long roomTypeId, UpdateRoomTypeResource resource) {
        return new UpdateRoomTypeCommand(roomTypeId, resource.name(), resource.capacity(), resource.bedConfiguration(),
                resource.baseNightlyRate(), ActivationStatus.fromValue(resource.status()));
    }

    public static CreateRoomCommand toCommand(Long propertyId, CreateRoomResource resource) {
        return new CreateRoomCommand(propertyId, resource.number(), resource.roomTypeId(), resource.floor());
    }

    public static UpdateRoomCommand toCommand(Long roomId, UpdateRoomResource resource) {
        return new UpdateRoomCommand(roomId, resource.number(), resource.roomTypeId(), resource.floor());
    }

    public static SetRoomStatusCommand toCommand(Long roomId, SetRoomStatusResource resource) {
        var status = AVAILABLE_STATUS.equalsIgnoreCase(resource.status().trim()) ? null : OperationalStatus.fromValue(resource.status());
        return new SetRoomStatusCommand(roomId, status, resource.startDate(), resource.endDate(), resource.reason());
    }

    public static CreateRatePlanCommand toCommand(Long propertyId, CreateRatePlanResource resource) {
        return new CreateRatePlanCommand(propertyId, resource.name(), resource.refundable(), resource.cancellationPolicy(),
                services(resource.includedServices()), resource.roomTypeIds());
    }

    public static UpdateRatePlanCommand toCommand(Long ratePlanId, UpdateRatePlanResource resource) {
        return new UpdateRatePlanCommand(ratePlanId, resource.name(), resource.refundable(), resource.cancellationPolicy(),
                services(resource.includedServices()), resource.roomTypeIds(), ActivationStatus.fromValue(resource.status()));
    }

    public static SetDailyRatesCommand toCommand(Long ratePlanId, SetDailyRatesResource resource) {
        return new SetDailyRatesCommand(ratePlanId, resource.roomTypeId(), resource.startDate(), resource.endDate(), resource.amount());
    }

    private static List<IncludedServices> services(List<String> values) {
        return values.stream().map(IncludedServices::fromValue).toList();
    }
}
