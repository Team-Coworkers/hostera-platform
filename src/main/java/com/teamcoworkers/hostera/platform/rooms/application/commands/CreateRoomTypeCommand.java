package com.teamcoworkers.hostera.platform.rooms.application.commands;

import java.math.BigDecimal;

/** Creates an active room type in a property. */
public record CreateRoomTypeCommand(Long propertyId, String name, Integer capacity, String bedConfiguration, BigDecimal baseNightlyRate) {
}
