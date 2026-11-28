package com.teamcoworkers.hostera.platform.iam.application.internal.commandservices;

import com.teamcoworkers.hostera.platform.iam.application.commands.SignInCommand;
import com.teamcoworkers.hostera.platform.iam.application.commands.SignUpCommand;
import com.teamcoworkers.hostera.platform.iam.application.errors.IamError;
import com.teamcoworkers.hostera.platform.iam.application.internal.outboundservices.acl.ExternalPropertyService;
import com.teamcoworkers.hostera.platform.iam.application.internal.outboundservices.hashing.HashingService;
import com.teamcoworkers.hostera.platform.iam.application.internal.outboundservices.tokens.TokenService;
import com.teamcoworkers.hostera.platform.iam.domain.model.aggregates.User;
import com.teamcoworkers.hostera.platform.iam.domain.model.valueobjects.UserRole;
import com.teamcoworkers.hostera.platform.iam.domain.repositories.RoleRepository;
import com.teamcoworkers.hostera.platform.iam.domain.repositories.UserRepository;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserCommandServiceImplTest {
    @Mock private UserRepository userRepository;
    @Mock private HashingService hashingService;
    @Mock private TokenService tokenService;
    @Mock private RoleRepository roleRepository;
    @Mock private ExternalPropertyService externalPropertyService;

    private UserCommandServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new UserCommandServiceImpl(userRepository, hashingService, tokenService, roleRepository, externalPropertyService);
        lenient().when(hashingService.encode(anyString())).thenReturn("hashed");
        lenient().when(roleRepository.findByName(any())).thenReturn(Optional.empty());
        lenient().when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void signUpStartsANewOrganizationAfterTheLatestOne() {
        when(userRepository.findLatestOrganizationId()).thenReturn(2L);
        when(externalPropertyService.fetchLatestOrganizationId()).thenReturn(3L);

        var result = service.handle(new SignUpCommand("maria.quispe", "HosteraDemo2026", "María Quispe"));

        assertThat(result).isInstanceOf(Result.Success.class);
        var user = ((Result.Success<User, IamError>) result).value();
        assertThat(user.getOrganizationId()).isEqualTo(4L);
        assertThat(user.getRole()).isEqualTo(UserRole.OPERATIONS_MANAGER);
        assertThat(user.getFullName()).isEqualTo("María Quispe");
    }

    @Test
    void signUpRejectsATakenUsername() {
        when(userRepository.existsByUsername("demo.hostera")).thenReturn(true);

        var result = service.handle(new SignUpCommand("demo.hostera", "HosteraDemo2026", "Lucía Martín", 1L, UserRole.OPERATOR));

        assertThat(result).isEqualTo(Result.failure(IamError.USERNAME_ALREADY_TAKEN));
        verify(userRepository, never()).save(any());
    }

    @Test
    void signUpRejectsAShortPasswordOrFullName() {
        assertThat(service.handle(new SignUpCommand("ana", "short", "Ana Ríos"))).isEqualTo(Result.failure(IamError.INVALID_INPUT));
        assertThat(service.handle(new SignUpCommand("ana", "HosteraDemo2026", "A", 1L, UserRole.OPERATOR)))
                .isEqualTo(Result.failure(IamError.INVALID_INPUT));
    }

    @Test
    void signInWithAWrongPasswordAnswersInvalidCredentials() {
        var user = User.reconstitute(1L, "demo.hostera", "hashed", "Lucía Martín", UserRole.OPERATIONS_MANAGER, 1L, Set.of());
        when(userRepository.findByUsername("demo.hostera")).thenReturn(Optional.of(user));
        when(hashingService.matches("wrong", "hashed")).thenReturn(false);

        assertThat(service.handle(new SignInCommand("demo.hostera", "wrong"))).isEqualTo(Result.failure(IamError.INVALID_CREDENTIALS));
    }
}
