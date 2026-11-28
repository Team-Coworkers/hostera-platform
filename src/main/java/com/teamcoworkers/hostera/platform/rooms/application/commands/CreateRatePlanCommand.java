package com.teamcoworkers.hostera.platform.rooms.application.commands;

import java.util.List;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.IncludedServices;

/** Creates an active rate plan; an empty list of room types sells every room type. */
public record CreateRatePlanCommand(Long propertyId, String name, boolean refundable, String cancellationPolicy, List<IncludedServices> includedServices, List<Long> roomTypeIds) {
}
