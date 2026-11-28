package com.teamcoworkers.hostera.platform.accesscontrol.application.commandservices;

import com.teamcoworkers.hostera.platform.accesscontrol.application.commands.EndGuestKeyCardsCommand;
import com.teamcoworkers.hostera.platform.accesscontrol.application.commands.IssueGuestKeyCardsCommand;
import com.teamcoworkers.hostera.platform.accesscontrol.application.commands.IssueStaffCredentialCommand;
import com.teamcoworkers.hostera.platform.accesscontrol.application.commands.ReplaceCredentialCommand;
import com.teamcoworkers.hostera.platform.accesscontrol.application.commands.RevokeCredentialCommand;
import com.teamcoworkers.hostera.platform.accesscontrol.application.errors.CredentialError;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.aggregates.Credential;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;

import java.util.List;

public interface CredentialCommandService {
    Result<List<Credential>, CredentialError> handle(IssueGuestKeyCardsCommand command);
    Result<Credential, CredentialError> handle(IssueStaffCredentialCommand command);
    Result<Credential, CredentialError> handle(RevokeCredentialCommand command);
    /** @return the new credential */
    Result<Credential, CredentialError> handle(ReplaceCredentialCommand command);
    /** @return the key cards that were ended */
    Result<List<Credential>, CredentialError> handle(EndGuestKeyCardsCommand command);
}
