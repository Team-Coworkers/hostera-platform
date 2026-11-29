package com.teamcoworkers.hostera.platform.accesscontrol.application.internal.outboundservices.acl;

import com.teamcoworkers.hostera.platform.organizations.interfaces.acl.OrganizationsContextFacade;
import org.springframework.stereotype.Service;

import java.util.Optional;

/** What the access control context asks the organizations context about the staff. */
@Service
public class ExternalStaffService {
    private final OrganizationsContextFacade organizationsContextFacade;

    public ExternalStaffService(OrganizationsContextFacade organizationsContextFacade) {
        this.organizationsContextFacade = organizationsContextFacade;
    }

    /** @return the name of the staff member when it works at the property */
    public Optional<String> fetchStaffMemberName(Long staffMemberId, Long propertyId) {
        if (!organizationsContextFacade.isStaffMemberOfProperty(staffMemberId, propertyId)) return Optional.empty();
        return organizationsContextFacade.fetchStaffMemberName(staffMemberId);
    }
}
