package com.teamcoworkers.hostera.platform.accesscontrol.interfaces.rest;

import com.teamcoworkers.hostera.platform.accesscontrol.application.queries.GetAllAccessEventsByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.accesscontrol.application.queryservices.AccessEventQueryService;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.queries.AccessEventCriteria;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.AccessPoint;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.AccessResult;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CardId;
import com.teamcoworkers.hostera.platform.accesscontrol.interfaces.rest.resources.AccessEventResource;
import com.teamcoworkers.hostera.platform.accesscontrol.interfaces.rest.transform.AccessControlResourceAssembler;
import com.teamcoworkers.hostera.platform.shared.interfaces.rest.transform.ContextResponses;
import com.teamcoworkers.hostera.platform.shared.interfaces.rest.transform.ProblemDetails;
import com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices.PropertyClock;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/properties/{propertyId}/access-events", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Access events", description = "Cards presented at the readers of the properties")
public class PropertyAccessEventsController {
    /** Largest page of access events. */
    public static final int MAX_PAGE_SIZE = 200;
    /** Header with the number of events that match the filters. */
    public static final String TOTAL_COUNT_HEADER = "X-Total-Count";

    private final AccessEventQueryService queryService;

    public PropertyAccessEventsController(AccessEventQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    @Operation(summary = "List the access events of a property",
            description = "The newest first, one page at a time. The X-Total-Count header has the number of matching events.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Access events retrieved"),
            @ApiResponse(responseCode = "400", description = "InvalidInput")})
    public ResponseEntity<List<AccessEventResource>> getAll(@PathVariable Long propertyId,
                                                            @RequestParam(required = false) Instant from,
                                                            @RequestParam(required = false) Instant to,
                                                            @RequestParam(required = false) @Parameter(example = "denied") String result,
                                                            @RequestParam(required = false) String holderName,
                                                            @RequestParam(required = false) Long credentialId,
                                                            @RequestParam(required = false) String cardId,
                                                            @RequestParam(required = false) @Parameter(example = "room-door") String accessPoint,
                                                            @RequestParam(required = false) Long roomId,
                                                            @RequestParam(defaultValue = "1") int page,
                                                            @RequestParam(defaultValue = "50") int pageSize) {
        if (page < 1) throw new IllegalArgumentException("The page must be 1 or greater");
        if (pageSize < 1 || pageSize > MAX_PAGE_SIZE)
            throw new IllegalArgumentException("The page size must be between 1 and %d".formatted(MAX_PAGE_SIZE));
        if (from != null && to != null && from.isAfter(to)) throw new IllegalArgumentException("The start of the search must not be after its end");
        var criteria = new AccessEventCriteria(propertyId, from, to, result == null ? null : AccessResult.fromValue(result),
                holderName, credentialId, cardId == null ? null : new CardId(cardId).value(),
                accessPoint == null ? null : AccessPoint.fromValue(accessPoint), roomId);
        var accessEvents = queryService.handle(new GetAllAccessEventsByPropertyIdQuery(criteria, page, pageSize));
        return ResponseEntity.ok().header(TOTAL_COUNT_HEADER, String.valueOf(accessEvents.totalCount()))
                .body(accessEvents.accessEvents().stream().map(AccessControlResourceAssembler::toResource).toList());
    }
}
