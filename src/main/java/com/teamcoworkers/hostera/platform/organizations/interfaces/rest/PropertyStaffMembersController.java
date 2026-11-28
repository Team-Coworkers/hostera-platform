package com.teamcoworkers.hostera.platform.organizations.interfaces.rest;

import com.teamcoworkers.hostera.platform.organizations.application.queries.GetAllStaffMembersQuery;
import com.teamcoworkers.hostera.platform.organizations.application.queryservices.StaffMemberQueryService;
import com.teamcoworkers.hostera.platform.organizations.interfaces.rest.resources.StaffMemberResource;
import com.teamcoworkers.hostera.platform.organizations.interfaces.rest.transform.StaffMemberResourceFromEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Comparator;
import java.util.List;

/** Staff members of one property, as the access control screens list them. */
@RestController
@RequestMapping(value = "/api/v1/properties/{propertyId}/staff-members", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Staff members", description = "People who work at the properties")
public class PropertyStaffMembersController {
    private final StaffMemberQueryService queryService;

    public PropertyStaffMembersController(StaffMemberQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    @Operation(summary = "List the staff members of a property", description = "Ordered by name.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Staff members retrieved"),
            @ApiResponse(responseCode = "404", description = "PropertyNotFound")})
    public ResponseEntity<List<StaffMemberResource>> getAll(@PathVariable @Parameter(example = "1") Long propertyId) {
        var items = queryService.handle(new GetAllStaffMembersQuery(propertyId)).stream()
                .map(StaffMemberResourceFromEntityAssembler::toResourceFromEntity)
                .sorted(Comparator.comparing(StaffMemberResource::name)).toList();
        return ResponseEntity.ok(items);
    }
}
