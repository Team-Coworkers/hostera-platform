package com.teamcoworkers.hostera.platform.iam.application.commandservices;

import com.teamcoworkers.hostera.platform.iam.application.commands.SignInCommand;
import com.teamcoworkers.hostera.platform.iam.application.commands.SignUpCommand;
import com.teamcoworkers.hostera.platform.iam.application.commands.UpdateUserProfileCommand;
import com.teamcoworkers.hostera.platform.iam.application.errors.IamError;
import com.teamcoworkers.hostera.platform.iam.domain.model.aggregates.User;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.apache.commons.lang3.tuple.ImmutablePair;

/** Application service contract for IAM user commands. */
public interface UserCommandService {
    /** @return the signed-in user with its bearer token, or {@code InvalidCredentials} */
    Result<ImmutablePair<User, String>, IamError> handle(SignInCommand command);

    /** @return the registered user, or the reason it could not be registered */
    Result<User, IamError> handle(SignUpCommand command);

    /** @return the user with its new profile */
    Result<User, IamError> handle(UpdateUserProfileCommand command);
}
