package com.teamcoworkers.hostera.platform.iam.interfaces.acl;

import com.teamcoworkers.hostera.platform.iam.application.commands.SignUpCommand;
import com.teamcoworkers.hostera.platform.iam.application.commands.UpdateUserProfileCommand;
import com.teamcoworkers.hostera.platform.iam.application.commandservices.UserCommandService;
import com.teamcoworkers.hostera.platform.iam.application.queries.GetUserByIdQuery;
import com.teamcoworkers.hostera.platform.iam.application.queries.GetUserByUsernameQuery;
import com.teamcoworkers.hostera.platform.iam.application.queryservices.UserQueryService;
import com.teamcoworkers.hostera.platform.iam.domain.model.valueobjects.UserRole;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.springframework.stereotype.Service;

/** Anti-corruption layer facade that other bounded contexts use to reach the IAM users. */
@Service
public class IamContextFacade {
    private final UserCommandService userCommandService;
    private final UserQueryService userQueryService;

    public IamContextFacade(UserCommandService userCommandService, UserQueryService userQueryService) {
        this.userCommandService = userCommandService;
        this.userQueryService = userQueryService;
    }

    /** @return the id of the user that starts a new organization, or 0 when it could not be created */
    public Long createUser(String username, String password, String fullName) {
        return idOf(userCommandService.handle(new SignUpCommand(username, password, fullName)));
    }

    /** @return the id of the user created in the given organization, or 0 when it could not be created */
    public Long createUser(String username, String password, String fullName, UserRole role, Long organizationId) {
        return idOf(userCommandService.handle(new SignUpCommand(username, password, fullName, organizationId, role)));
    }

    /** @return whether the profile of the user was changed */
    public boolean updateUserProfile(Long userId, String fullName, UserRole role) {
        return userCommandService.handle(new UpdateUserProfileCommand(userId, fullName, role)).isSuccess();
    }

    /** @return the id of the user, or 0 when no user has the username */
    public Long fetchUserIdByUsername(String username) {
        return userQueryService.handle(new GetUserByUsernameQuery(username)).map(user -> user.getId()).orElse(0L);
    }

    /** @return the username of the user, or an empty text when the user does not exist */
    public String fetchUsernameByUserId(Long userId) {
        return userQueryService.handle(new GetUserByIdQuery(userId)).map(user -> user.getUsername()).orElse("");
    }

    private static Long idOf(Result<? extends com.teamcoworkers.hostera.platform.iam.domain.model.aggregates.User, ?> result) {
        return result instanceof Result.Success<?, ?>(var user) ? ((com.teamcoworkers.hostera.platform.iam.domain.model.aggregates.User) user).getId() : 0L;
    }
}
