package com.teamcoworkers.hostera.platform.iam.interfaces.rest.transform;

import com.teamcoworkers.hostera.platform.iam.application.commands.SignUpCommand;
import com.teamcoworkers.hostera.platform.iam.interfaces.rest.resources.SignUpResource;

/** Translates a {@link SignUpResource} into a {@link SignUpCommand}. */
public final class SignUpCommandFromResourceAssembler {
    private SignUpCommandFromResourceAssembler() {
    }

    public static SignUpCommand toCommandFromResource(SignUpResource resource) {
        return new SignUpCommand(resource.username(), resource.password(), resource.fullName());
    }
}
