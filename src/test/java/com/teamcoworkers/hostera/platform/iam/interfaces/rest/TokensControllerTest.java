package com.teamcoworkers.hostera.platform.iam.interfaces.rest;

import com.teamcoworkers.hostera.platform.iam.application.commands.SignInCommand;
import com.teamcoworkers.hostera.platform.iam.application.commandservices.UserCommandService;
import com.teamcoworkers.hostera.platform.iam.application.errors.IamError;
import com.teamcoworkers.hostera.platform.iam.domain.model.aggregates.User;
import com.teamcoworkers.hostera.platform.iam.domain.model.valueobjects.UserRole;
import com.teamcoworkers.hostera.platform.iam.interfaces.rest.resources.AuthenticatedUserResource;
import com.teamcoworkers.hostera.platform.iam.interfaces.rest.resources.SignInResource;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TokensControllerTest {
    @Mock
    private UserCommandService userCommandService;

    private AuthenticationController authenticationController;
    private TokensController tokensController;

    @BeforeEach
    void setUp() {
        authenticationController = new AuthenticationController(userCommandService);
        tokensController = new TokensController(userCommandService);
    }

    @Test
    void signInReturnsTheProfileAndTheToken() {
        var user = User.reconstitute(1L, "demo.hostera", "hashed", "Lucía Martín", UserRole.OPERATIONS_MANAGER, 1L, Set.of());
        when(userCommandService.handle(any(SignInCommand.class))).thenReturn(Result.success(ImmutablePair.of(user, "jwt")));

        var response = authenticationController.signIn(new SignInResource("demo.hostera", "HosteraDemo2026"));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        var body = (AuthenticatedUserResource) response.getBody();
        assertEquals("Lucía Martín", body.fullName());
        assertEquals("OperationsManager", body.role());
        assertEquals(1L, body.organizationId());
        assertEquals("jwt", body.token());
    }

    @Test
    void wrongCredentialsAnswerInvalidCredentials() {
        when(userCommandService.handle(any(SignInCommand.class))).thenReturn(Result.failure(IamError.INVALID_CREDENTIALS));

        var response = tokensController.generateToken(new SignInResource("demo.hostera", "wrong"));

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("InvalidCredentials", ((ProblemDetail) response.getBody()).getTitle());
    }
}
