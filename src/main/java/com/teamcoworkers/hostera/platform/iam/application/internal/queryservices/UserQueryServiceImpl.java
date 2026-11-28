package com.teamcoworkers.hostera.platform.iam.application.internal.queryservices;

import com.teamcoworkers.hostera.platform.iam.application.queries.GetAllUsersByOrganizationIdQuery;
import com.teamcoworkers.hostera.platform.iam.application.queries.GetAllUsersQuery;
import com.teamcoworkers.hostera.platform.iam.application.queries.GetUserByIdQuery;
import com.teamcoworkers.hostera.platform.iam.application.queries.GetUserByUsernameQuery;
import com.teamcoworkers.hostera.platform.iam.application.queryservices.UserQueryService;
import com.teamcoworkers.hostera.platform.iam.domain.model.aggregates.User;
import com.teamcoworkers.hostera.platform.iam.domain.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Application service that resolves IAM user read queries. */
@Service
public class UserQueryServiceImpl implements UserQueryService {
    private final UserRepository userRepository;

    public UserQueryServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public List<User> handle(GetAllUsersQuery query) {
        return userRepository.findAll();
    }

    @Override
    public List<User> handle(GetAllUsersByOrganizationIdQuery query) {
        return userRepository.findAllByOrganizationId(query.organizationId());
    }

    @Override
    public Optional<User> handle(GetUserByIdQuery query) {
        return userRepository.findById(query.userId());
    }

    @Override
    public Optional<User> handle(GetUserByUsernameQuery query) {
        return userRepository.findByUsername(query.username());
    }
}
