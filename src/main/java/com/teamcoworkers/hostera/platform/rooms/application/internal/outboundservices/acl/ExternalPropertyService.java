package com.teamcoworkers.hostera.platform.rooms.application.internal.outboundservices.acl;

import com.teamcoworkers.hostera.platform.organizations.interfaces.acl.OrganizationsContextFacade;
import org.springframework.stereotype.Service;

import java.util.Optional;

/** What the rooms context asks the organizations context about the properties. */
@Service("roomsExternalPropertyService")
public class ExternalPropertyService {
    private final OrganizationsContextFacade organizationsContextFacade;

    public ExternalPropertyService(OrganizationsContextFacade organizationsContextFacade) {
        this.organizationsContextFacade = organizationsContextFacade;
    }

    public boolean existsProperty(Long propertyId) {
        return organizationsContextFacade.existsPropertyById(propertyId);
    }

    /** @return the currency of the property, such as {@code PEN}, or empty when it does not exist */
    public Optional<String> fetchCurrency(Long propertyId) {
        return organizationsContextFacade.fetchPropertySummary(propertyId).map(OrganizationsContextFacade.PropertySummary::currency);
    }
}
