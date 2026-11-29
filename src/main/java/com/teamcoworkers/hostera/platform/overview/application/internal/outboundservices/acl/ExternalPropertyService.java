package com.teamcoworkers.hostera.platform.overview.application.internal.outboundservices.acl;

import com.teamcoworkers.hostera.platform.organizations.interfaces.acl.OrganizationsContextFacade;
import org.springframework.stereotype.Service;

import java.util.Optional;

/** What the overview context reads from the organizations context: the name and the currency of a property. */
@Service("overviewExternalPropertyService")
public class ExternalPropertyService {
    private final OrganizationsContextFacade organizationsContextFacade;

    public ExternalPropertyService(OrganizationsContextFacade organizationsContextFacade) {
        this.organizationsContextFacade = organizationsContextFacade;
    }

    /** Name and currency of a property. */
    public record PropertyFact(String name, String currency) {
    }

    public Optional<PropertyFact> fetchProperty(Long propertyId) {
        return organizationsContextFacade.fetchPropertySummary(propertyId)
                .map(property -> new PropertyFact(property.name(), property.currency()));
    }
}
