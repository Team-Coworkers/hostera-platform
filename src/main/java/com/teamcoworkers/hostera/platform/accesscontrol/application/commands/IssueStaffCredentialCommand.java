package com.teamcoworkers.hostera.platform.accesscontrol.application.commands;

import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CardId;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.StaffScope;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.ValidityPeriod;

/** Encodes the credential of a staff member. */
public record IssueStaffCredentialCommand(Long propertyId, Long staffMemberId, StaffScope scope, ValidityPeriod validityPeriod, CardId cardId, Long issuedBy) {
}
