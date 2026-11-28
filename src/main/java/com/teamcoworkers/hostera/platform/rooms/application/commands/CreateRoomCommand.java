package com.teamcoworkers.hostera.platform.rooms.application.commands;

/** Creates a room of an active room type of the same property. */
public record CreateRoomCommand(Long propertyId, String number, Long roomTypeId, Integer floor) {
}
