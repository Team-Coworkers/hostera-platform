package com.teamcoworkers.hostera.platform.rooms.application.commands;

import java.math.BigDecimal;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.ActivationStatus;

/** Changes a room type; an inactive type keeps its rooms but takes no new ones. */
public record UpdateRoomTypeCommand(Long roomTypeId, String name, Integer capacity, String bedConfiguration, BigDecimal baseNightlyRate, ActivationStatus status) {
}
