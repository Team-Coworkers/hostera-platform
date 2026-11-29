package com.teamcoworkers.hostera.platform.iam.infrastructure.authorization.sfs.pipeline;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.InsufficientAuthenticationException;

import static org.assertj.core.api.Assertions.assertThat;

class UnauthorizedRequestHandlerEntryPointTest {
    @Test
    void aRequestWithoutATokenAnswersAuthenticationRequired() throws Exception {
        var request = new MockHttpServletRequest("GET", "/api/v1/properties");
        var response = new MockHttpServletResponse();

        new UnauthorizedRequestHandlerEntryPoint().commence(request, response, new InsufficientAuthenticationException("No token"));

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getHeader("WWW-Authenticate")).isEqualTo("Bearer");
        assertThat(response.getContentAsString()).contains("\"title\":\"AuthenticationRequired\"").contains("about:blank");
    }
}
