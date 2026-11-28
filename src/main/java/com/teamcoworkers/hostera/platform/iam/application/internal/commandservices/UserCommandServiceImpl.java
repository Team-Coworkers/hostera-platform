package com.teamcoworkers.hostera.platform.iam.application.internal.commandservices;

import com.teamcoworkers.hostera.platform.iam.application.commands.SignInCommand;
import com.teamcoworkers.hostera.platform.iam.application.commands.SignUpCommand;
import com.teamcoworkers.hostera.platform.iam.application.commands.UpdateUserProfileCommand;
import com.teamcoworkers.hostera.platform.iam.application.commandservices.UserCommandService;
import com.teamcoworkers.hostera.platform.iam.application.errors.IamError;
import com.teamcoworkers.hostera.platform.iam.application.internal.outboundservices.acl.ExternalPropertyService;
import com.teamcoworkers.hostera.platform.iam.application.internal.outboundservices.hashing.HashingService;
import com.teamcoworkers.hostera.platform.iam.application.internal.outboundservices.tokens.TokenService;
import com.teamcoworkers.hostera.platform.iam.domain.model.aggregates.User;
import com.teamcoworkers.hostera.platform.iam.domain.model.entities.Role;
import com.teamcoworkers.hostera.platform.iam.domain.model.valueobjects.Roles;
import com.teamcoworkers.hostera.platform.iam.domain.model.valueobjects.UserRole;
import com.teamcoworkers.hostera.platform.iam.domain.repositories.RoleRepository;
import com.teamcoworkers.hostera.platform.iam.domain.repositories.UserRepository;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Application service that signs users in and up. A user who signs up without an organization
 * starts a new one and manages its operations.
 */
@Service
public class UserCommandServiceImpl implements UserCommandService {
    private final UserRepository userRepository;
    private final HashingService hashingService;
    private final TokenService tokenService;
    private final RoleRepository roleRepository;
    private final ExternalPropertyService externalPropertyService;

    public UserCommandServiceImpl(UserRepository userRepository, HashingService hashingService, TokenService tokenService,
                                  RoleRepository roleRepository, ExternalPropertyService externalPropertyService) {
        this.userRepository = userRepository;
        this.hashingService = hashingService;
        this.tokenService = tokenService;
        this.roleRepository = roleRepository;
        this.externalPropertyService = externalPropertyService;
    }

    @Override
    public Result<ImmutablePair<User, String>, IamError> handle(SignInCommand command) {
        if (command == null || command.username() == null || command.username().isBlank()
                || command.password() == null || command.password().isEmpty())
            return Result.failure(IamError.INVALID_INPUT);
        var user = userRepository.findByUsername(command.username().trim());
        if (user.isEmpty() || !hashingService.matches(command.password(), user.get().getPassword()))
            return Result.failure(IamError.INVALID_CREDENTIALS);
        return Result.success(ImmutablePair.of(user.get(), tokenService.generateToken(user.get().getUsername())));
    }

    @Override
    @Transactional
    public Result<User, IamError> handle(SignUpCommand command) {
        if (command == null || command.password() == null || command.password().length() < SignUpCommand.PASSWORD_MIN_LENGTH
                || command.password().length() > SignUpCommand.PASSWORD_MAX_LENGTH)
            return Result.failure(IamError.INVALID_INPUT);
        var organizationId = command.organizationId() == null ? nextOrganizationId() : command.organizationId();
        var role = command.organizationId() == null ? UserRole.OPERATIONS_MANAGER
                : command.role() == null ? UserRole.OPERATOR : command.role();
        User user;
        try {
            user = new User(command.username(), hashingService.encode(command.password()), command.fullName(), role,
                    organizationId, List.of(defaultRole()));
        } catch (IllegalArgumentException | NullPointerException exception) {
            return Result.failure(IamError.INVALID_INPUT);
        }
        if (userRepository.existsByUsername(user.getUsername())) return Result.failure(IamError.USERNAME_ALREADY_TAKEN);
        try {
            return Result.success(userRepository.save(user));
        } catch (DataIntegrityViolationException exception) {
            return Result.failure(IamError.USERNAME_ALREADY_TAKEN);
        }
    }

    @Override
    @Transactional
    public Result<User, IamError> handle(UpdateUserProfileCommand command) {
        var user = userRepository.findById(command.userId());
        if (user.isEmpty()) return Result.failure(IamError.USER_NOT_FOUND);
        var current = user.get();
        if (current.getFullName().equals(command.fullName() == null ? null : command.fullName().trim())
                && current.getRole() == command.role())
            return Result.success(current);
        try {
            return Result.success(userRepository.save(current.updateProfile(command.fullName(), command.role())));
        } catch (IllegalArgumentException | NullPointerException exception) {
            return Result.failure(IamError.INVALID_INPUT);
        }
    }

    private long nextOrganizationId() {
        return Math.max(userRepository.findLatestOrganizationId(), externalPropertyService.fetchLatestOrganizationId()) + 1;
    }

    /** The role of Spring Security that every registered user receives. */
    private Role defaultRole() {
        return roleRepository.findByName(Roles.ROLE_USER).orElseGet(Role::getDefaultRole);
    }
}
