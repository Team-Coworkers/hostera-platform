package com.teamcoworkers.hostera.platform.rooms.application.commands;

import java.util.List;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.IncludedServices;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.ActivationStatus;

/** Changes the conditions of a rate plan, or deactivates it. */
public record UpdateRatePlanCommand(Long ratePlanId, String name, boolean refundable, String cancellationPolicy, List<IncludedServices> includedServices, List<Long> roomTypeIds, ActivationStatus status) {
}
