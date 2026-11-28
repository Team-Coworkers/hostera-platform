package com.teamcoworkers.hostera.platform.iam.application.queryservices;

import com.teamcoworkers.hostera.platform.iam.application.queries.GetAllUsersByOrganizationIdQuery;
import com.teamcoworkers.hostera.platform.iam.application.queries.GetAllUsersQuery;
import com.teamcoworkers.hostera.platform.iam.application.queries.GetUserByIdQuery;
import com.teamcoworkers.hostera.platform.iam.application.queries.GetUserByUsernameQuery;
import com.teamcoworkers.hostera.platform.iam.domain.model.aggregates.User;

import java.util.List;
import java.util.Optional;

/** Application service contract for IAM user read queries. */
public interface UserQueryService {
    List<User> handle(GetAllUsersQuery query);
    List<User> handle(GetAllUsersByOrganizationIdQuery query);
    Optional<User> handle(GetUserByIdQuery query);
    Optional<User> handle(GetUserByUsernameQuery query);
}
