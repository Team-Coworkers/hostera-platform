package com.teamcoworkers.hostera.platform.accesscontrol.application.commands;

import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.AccessPoint;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CardId;
import java.time.Instant;

/** Records a card presented at a reader of a property. */
public record RecordAccessEventCommand(Long propertyId, CardId cardId, AccessPoint accessPoint, Long roomId, Instant occurredAt) {
}
