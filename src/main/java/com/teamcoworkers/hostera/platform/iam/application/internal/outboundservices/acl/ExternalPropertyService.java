package com.teamcoworkers.hostera.platform.iam.application.internal.outboundservices.acl;

import com.teamcoworkers.hostera.platform.organizations.interfaces.acl.OrganizationsContextFacade;
import org.springframework.stereotype.Service;

import java.util.Optional;

/** What the IAM context asks the organizations context about the properties. */
@Service("iamExternalPropertyService")
public class ExternalPropertyService {
    private final OrganizationsContextFacade organizationsContextFacade;

    public ExternalPropertyService(OrganizationsContextFacade organizationsContextFacade) {
        this.organizationsContextFacade = organizationsContextFacade;
    }

    /** @return the organization of the property, or empty when the property does not exist */
    public Optional<Long> fetchOrganizationIdByPropertyId(Long propertyId) {
        return organizationsContextFacade.fetchOrganizationIdByPropertyId(propertyId);
    }

    /** @return the highest organization id among the properties, or 0 without properties */
    public long fetchLatestOrganizationId() {
        return organizationsContextFacade.fetchLatestOrganizationId();
    }
}
