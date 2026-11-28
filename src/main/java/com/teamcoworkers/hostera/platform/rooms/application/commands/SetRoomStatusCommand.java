package com.teamcoworkers.hostera.platform.rooms.application.commands;

import java.time.LocalDate;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.OperationalStatus;

/** Gives a room an operational status from the start to the end date, both included; a {@code null} status makes those days available again. */
public record SetRoomStatusCommand(Long roomId, OperationalStatus status, LocalDate startDate, LocalDate endDate, String reason) {
}
