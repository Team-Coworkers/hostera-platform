package com.teamcoworkers.hostera.platform.iam.infrastructure.authorization.sfs.pipeline;

import com.teamcoworkers.hostera.platform.iam.application.internal.outboundservices.acl.ExternalPropertyService;
import com.teamcoworkers.hostera.platform.iam.interfaces.acl.AuthenticatedUserAccessor;
import com.teamcoworkers.hostera.platform.shared.infrastructure.authorization.PropertyAccessPolicy;
import com.teamcoworkers.hostera.platform.shared.infrastructure.authorization.PropertyScopeResolver;
import com.teamcoworkers.hostera.platform.shared.interfaces.rest.ContextErrorException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * Limits every request to the properties of the organization of the signed-in user.
 * <p>
 * The interceptor reads each path variable that a {@link PropertyScopeResolver} knows, such as
 * {@code propertyId}, {@code roomId} or {@code bookingId}. When the resource does not exist, or its
 * property belongs to another organization, the controller does not run and the request gets the
 * not found response of the bounded context, so the resources of other organizations cannot be told
 * apart from missing ones. Requests without a signed-in user, such as signing in, are not checked.
 * </p>
 */
@Component
public class PropertyAccessInterceptor implements HandlerInterceptor, PropertyAccessPolicy {
    /** Name of the path variable of a property. */
    public static final String PROPERTY_ID_ROUTE_KEY = "propertyId";

    private final AuthenticatedUserAccessor authenticatedUserAccessor;
    private final ExternalPropertyService externalPropertyService;
    private final Map<String, PropertyScopeResolver> resolvers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    public PropertyAccessInterceptor(AuthenticatedUserAccessor authenticatedUserAccessor,
                                     ExternalPropertyService externalPropertyService,
                                     List<PropertyScopeResolver> resolvers) {
        this.authenticatedUserAccessor = authenticatedUserAccessor;
        this.externalPropertyService = externalPropertyService;
        resolvers.forEach(resolver -> resolver.routeKeys().forEach(key -> this.resolvers.put(key, resolver)));
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        var user = authenticatedUserAccessor.authenticatedUser();
        if (user.isEmpty()) return true;
        @SuppressWarnings("unchecked")
        var variables = (Map<String, String>) request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        if (variables == null) return true;
        for (var variable : variables.entrySet()) {
            var resolver = resolvers.get(variable.getKey());
            if (resolver == null) continue;
            Long id;
            try {
                id = Long.valueOf(variable.getValue());
            } catch (NumberFormatException exception) {
                continue;
            }
            var propertyId = resolver.findPropertyId(variable.getKey(), id);
            var organizationId = propertyId.flatMap(externalPropertyService::fetchOrganizationIdByPropertyId);
            if (organizationId.isEmpty() || !Objects.equals(organizationId.get(), user.get().organizationId()))
                throw new ContextErrorException(resolver.notFoundError(variable.getKey()));
        }
        return true;
    }

    @Override
    public java.util.Optional<Long> currentOrganizationId() {
        return authenticatedUserAccessor.authenticatedUser().map(user -> user.organizationId());
    }

    @Override
    public boolean canAccessProperty(Long propertyId) {
        var user = authenticatedUserAccessor.authenticatedUser();
        if (user.isEmpty()) return true;
        return propertyId != null && externalPropertyService.fetchOrganizationIdByPropertyId(propertyId)
                .map(organizationId -> organizationId.equals(user.get().organizationId()))
                .orElse(false);
    }
}
