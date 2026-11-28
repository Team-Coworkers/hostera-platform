package com.teamcoworkers.hostera.platform.iam.application.internal.eventhandlers;

import com.teamcoworkers.hostera.platform.iam.application.commands.SeedRolesCommand;
import com.teamcoworkers.hostera.platform.iam.application.commandservices.RoleCommandService;
import com.teamcoworkers.hostera.platform.iam.domain.model.valueobjects.UserRole;
import com.teamcoworkers.hostera.platform.iam.interfaces.acl.IamContextFacade;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

/**
 * Seeds the roles of Spring Security and the demonstration accounts when the application starts.
 * <p>
 * {@code demo.hostera} operates the properties of organization 1 and {@code demo.arequipa} the
 * property of organization 2, so the demonstration shows that each organization only sees its own
 * properties. Both use the password {@value #DEMO_PASSWORD}. An account created before users had a
 * profile gets the demonstration full name and role.
 * </p>
 */
@Service
@Slf4j
public class ApplicationReadyEventHandler {
    static final String DEMO_PASSWORD = "HosteraDemo2026";

    private record DemoAccount(String username, String fullName, UserRole role, Long organizationId) {
    }

    private static final DemoAccount[] DEMO_ACCOUNTS = {
            new DemoAccount("demo.hostera", "Lucía Martín", UserRole.OPERATIONS_MANAGER, 1L),
            new DemoAccount("demo.arequipa", "Diego Quispe", UserRole.OPERATOR, 2L),
    };

    private final RoleCommandService roleCommandService;
    private final IamContextFacade iamContextFacade;
    private final boolean seedEnabled;

    public ApplicationReadyEventHandler(RoleCommandService roleCommandService, IamContextFacade iamContextFacade,
                                        @Value("${app.seed.enabled:true}") boolean seedEnabled) {
        this.roleCommandService = roleCommandService;
        this.iamContextFacade = iamContextFacade;
        this.seedEnabled = seedEnabled;
    }

    @Order(5)
    @EventListener
    public void on(ApplicationReadyEvent event) {
        roleCommandService.handle(new SeedRolesCommand());
        log.info("Roles seeding verification finished for {}", event.getApplicationContext().getId());
        if (seedEnabled) seedDemoAccounts();
    }

    private void seedDemoAccounts() {
        for (var account : DEMO_ACCOUNTS) {
            var userId = iamContextFacade.fetchUserIdByUsername(account.username());
            if (userId != 0) {
                if (!iamContextFacade.updateUserProfile(userId, account.fullName(), account.role()))
                    log.error("The profile of the demonstration account {} could not be updated", account.username());
                continue;
            }
            if (iamContextFacade.createUser(account.username(), DEMO_PASSWORD, account.fullName(), account.role(),
                    account.organizationId()) == 0)
                log.error("The demonstration account {} could not be created", account.username());
            else
                log.info("The demonstration account {} was created", account.username());
        }
    }
}
