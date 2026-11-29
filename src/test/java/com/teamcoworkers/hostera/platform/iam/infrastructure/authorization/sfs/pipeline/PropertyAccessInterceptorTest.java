package com.teamcoworkers.hostera.platform.iam.infrastructure.authorization.sfs.pipeline;

import com.teamcoworkers.hostera.platform.iam.application.internal.outboundservices.acl.ExternalPropertyService;
import com.teamcoworkers.hostera.platform.iam.interfaces.acl.AuthenticatedUser;
import com.teamcoworkers.hostera.platform.iam.interfaces.acl.AuthenticatedUserAccessor;
import com.teamcoworkers.hostera.platform.organizations.application.errors.OrganizationsError;
import com.teamcoworkers.hostera.platform.shared.application.errors.ContextError;
import com.teamcoworkers.hostera.platform.shared.infrastructure.authorization.PropertyScopeResolver;
import com.teamcoworkers.hostera.platform.shared.interfaces.rest.ContextErrorException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.servlet.HandlerMapping;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PropertyAccessInterceptorTest {
    private final ExternalPropertyService externalPropertyService = mock(ExternalPropertyService.class);

    private static final PropertyScopeResolver ROOMS = new PropertyScopeResolver() {
        @Override
        public Set<String> routeKeys() {
            return Set.of("roomId");
        }

        @Override
        public Optional<Long> findPropertyId(String routeKey, Long id) {
            return id == 5L ? Optional.of(3L) : Optional.empty();
        }

        @Override
        public ContextError notFoundError(String routeKey) {
            return OrganizationsError.PROPERTY_NOT_FOUND;
        }
    };

    private PropertyAccessInterceptor interceptorFor(Long organizationId) {
        AuthenticatedUserAccessor accessor = () -> organizationId == null
                ? Optional.empty() : Optional.of(new AuthenticatedUser(1L, "demo.hostera", organizationId));
        return new PropertyAccessInterceptor(accessor, externalPropertyService, List.of(ROOMS));
    }

    private static MockHttpServletRequest requestWith(Map<String, String> variables) {
        var request = new MockHttpServletRequest();
        request.setAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE, variables);
        return request;
    }

    @Test
    void aResourceOfTheOrganizationOfTheUserPasses() {
        when(externalPropertyService.fetchOrganizationIdByPropertyId(3L)).thenReturn(Optional.of(2L));

        assertThat(interceptorFor(2L).preHandle(requestWith(Map.of("roomId", "5")), new MockHttpServletResponse(), new Object())).isTrue();
    }

    @Test
    void aResourceOfAnotherOrganizationIsReportedAsMissing() {
        when(externalPropertyService.fetchOrganizationIdByPropertyId(3L)).thenReturn(Optional.of(2L));

        assertThatThrownBy(() -> interceptorFor(1L).preHandle(requestWith(Map.of("roomId", "5")), new MockHttpServletResponse(), new Object()))
                .isInstanceOf(ContextErrorException.class)
                .extracting(exception -> ((ContextErrorException) exception).error())
                .isEqualTo(OrganizationsError.PROPERTY_NOT_FOUND);
    }

    @Test
    void requestsWithoutASignedInUserAreNotChecked() {
        assertThat(interceptorFor(null).preHandle(requestWith(Map.of("roomId", "99")), new MockHttpServletResponse(), new Object())).isTrue();
        assertThat(interceptorFor(null).canAccessProperty(99L)).isTrue();
    }
}
