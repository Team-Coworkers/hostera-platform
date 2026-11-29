package com.teamcoworkers.hostera.platform.rooms.application.commands;

/** Deletes a room type that no room and no rate plan uses. */
public record DeleteRoomTypeCommand(Long roomTypeId) {
}
