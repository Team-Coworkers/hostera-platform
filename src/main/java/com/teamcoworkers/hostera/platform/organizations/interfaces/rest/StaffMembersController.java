package com.teamcoworkers.hostera.platform.organizations.interfaces.rest;

import com.teamcoworkers.hostera.platform.organizations.application.commands.DeleteStaffMemberCommand;
import com.teamcoworkers.hostera.platform.organizations.application.commandservices.StaffMemberCommandService;
import com.teamcoworkers.hostera.platform.organizations.application.queries.GetAllStaffMembersQuery;
import com.teamcoworkers.hostera.platform.organizations.application.queries.GetStaffMemberByIdQuery;
import com.teamcoworkers.hostera.platform.organizations.application.queryservices.StaffMemberQueryService;
import com.teamcoworkers.hostera.platform.organizations.interfaces.rest.resources.StaffMemberResource;
import com.teamcoworkers.hostera.platform.organizations.interfaces.rest.resources.SaveStaffMemberResource;
import com.teamcoworkers.hostera.platform.organizations.interfaces.rest.transform.StaffMemberResourceFromEntityAssembler;
import com.teamcoworkers.hostera.platform.shared.interfaces.rest.resources.MessageResource;
import com.teamcoworkers.hostera.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.teamcoworkers.hostera.platform.organizations.application.errors.OrganizationsError;
import com.teamcoworkers.hostera.platform.shared.infrastructure.authorization.PropertyAccessPolicy;
import com.teamcoworkers.hostera.platform.shared.interfaces.rest.transform.ProblemDetails;
import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RestController
@RequestMapping(value = "/api/v1/staff-members", produces = APPLICATION_JSON_VALUE)
@Tag(name = "Staff Members", description = "Staff of each property")
public class StaffMembersController {
    private final StaffMemberCommandService commandService;
    private final StaffMemberQueryService queryService;

    private final PropertyAccessPolicy propertyAccessPolicy;

    public StaffMembersController(StaffMemberCommandService commandService, StaffMemberQueryService queryService,
                                  PropertyAccessPolicy propertyAccessPolicy) {
        this.commandService = commandService;
        this.queryService = queryService;
        this.propertyAccessPolicy = propertyAccessPolicy;
    }

    @GetMapping
    @Operation(summary = "List the staff members", description = "Returns every staff member, optionally filtered by propertyId.")
    @ApiResponse(responseCode = "200", description = "Staff members retrieved")
    public ResponseEntity<?> getAll(
            @RequestParam(required = false) @Parameter(description = "Property where the staff members work", example = "1") Long propertyId) {
        if (propertyId != null && !propertyAccessPolicy.canAccessProperty(propertyId))
            return ProblemDetails.toResponse(OrganizationsError.PROPERTY_NOT_FOUND);
        var items = queryService.handle(new GetAllStaffMembersQuery(propertyId)).stream()
                .filter(member -> propertyAccessPolicy.canAccessProperty(member.getPropertyId()))
                .map(StaffMemberResourceFromEntityAssembler::toResourceFromEntity).toList();
        return ResponseEntity.ok(items);
    }

    @GetMapping("/{staffMemberId}")
    @Operation(summary = "Get a staff member by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Staff member found"),
            @ApiResponse(responseCode = "404", description = "Staff member not found")})
    public ResponseEntity<?> getById(@PathVariable Long staffMemberId) {
        return queryService.handle(new GetStaffMemberByIdQuery(staffMemberId))
                .map(StaffMemberResourceFromEntityAssembler::toResourceFromEntity)
                .map(ResponseEntity::ok)
                .<ResponseEntity<?>>map(resource -> resource)
                .orElseGet(() -> ProblemDetails.toResponse(OrganizationsError.STAFF_MEMBER_NOT_FOUND));
    }

    @PostMapping
    @Operation(summary = "Create a staff member")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Staff member created"),
            @ApiResponse(responseCode = "400", description = "Invalid data"),
            @ApiResponse(responseCode = "409", description = "Conflict with an existing staff member")})
    public ResponseEntity<?> create(@Valid @RequestBody SaveStaffMemberResource resource) {
        if (!propertyAccessPolicy.canAccessProperty(resource.propertyId()))
            return ProblemDetails.toResponse(OrganizationsError.PROPERTY_NOT_FOUND);
        var result = commandService.handle(StaffMemberResourceFromEntityAssembler.toCreateCommand(resource));
        return ResponseEntityAssembler.toResponseEntityFromResult(result, StaffMemberResourceFromEntityAssembler::toResourceFromEntity, HttpStatus.CREATED);
    }

    @PutMapping("/{staffMemberId}")
    @Operation(summary = "Update a staff member")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Staff member updated"),
            @ApiResponse(responseCode = "400", description = "Invalid data"),
            @ApiResponse(responseCode = "404", description = "Staff member not found")})
    public ResponseEntity<?> update(@PathVariable Long staffMemberId, @Valid @RequestBody SaveStaffMemberResource resource) {
        if (!propertyAccessPolicy.canAccessProperty(resource.propertyId()))
            return ProblemDetails.toResponse(OrganizationsError.PROPERTY_NOT_FOUND);
        var result = commandService.handle(StaffMemberResourceFromEntityAssembler.toUpdateCommand(staffMemberId, resource));
        return ResponseEntityAssembler.toResponseEntityFromResult(result, StaffMemberResourceFromEntityAssembler::toResourceFromEntity, HttpStatus.OK);
    }

    @DeleteMapping("/{staffMemberId}")
    @Operation(summary = "Delete a staff member")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Staff member deleted"),
            @ApiResponse(responseCode = "404", description = "Staff member not found")})
    public ResponseEntity<?> delete(@PathVariable Long staffMemberId) {
        var result = commandService.handle(new DeleteStaffMemberCommand(staffMemberId))
                .map(_ -> new MessageResource("Staff member successfully deleted"));
        return ResponseEntityAssembler.toResponseEntityFromResult(result, message -> message, HttpStatus.OK);
    }
}
