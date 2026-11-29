package com.teamcoworkers.hostera.platform.accesscontrol.domain.model.queries;

import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.AccessPoint;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.AccessResult;

import java.time.Instant;

/** Filters of the access events of a property; each one is ignored when it is {@code null}. */
public record AccessEventCriteria(Long propertyId, Instant from, Instant to, AccessResult result, String holderName,
                                  Long credentialId, String cardId, AccessPoint accessPoint, Long roomId) {
}
