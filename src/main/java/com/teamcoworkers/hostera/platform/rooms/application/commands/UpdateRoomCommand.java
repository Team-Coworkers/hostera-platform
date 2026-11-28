package com.teamcoworkers.hostera.platform.rooms.application.commands;

/** Changes the number, room type or floor of a room. */
public record UpdateRoomCommand(Long roomId, String number, Long roomTypeId, Integer floor) {
}
