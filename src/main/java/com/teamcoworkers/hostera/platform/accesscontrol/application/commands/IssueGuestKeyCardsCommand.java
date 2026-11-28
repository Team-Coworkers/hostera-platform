package com.teamcoworkers.hostera.platform.accesscontrol.application.commands;

import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CardId;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.ValidityPeriod;
import java.util.List;

/** Encodes the key cards of a checked-in booking; each card opens its room until the end of the stay. */
public record IssueGuestKeyCardsCommand(Long propertyId, Long bookingId, String bookingCode, Long roomId, String holderName, ValidityPeriod validityPeriod, List<CardId> cardIds, Long issuedBy) {
}
