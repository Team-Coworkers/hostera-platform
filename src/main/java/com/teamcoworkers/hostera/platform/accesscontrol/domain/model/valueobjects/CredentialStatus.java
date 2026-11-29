package com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects;

/** Status of a credential at a moment: it is scheduled before its start and expired after its end. */
public enum CredentialStatus {
    SCHEDULED("scheduled"),
    ACTIVE("active"),
    EXPIRED("expired"),
    REVOKED("revoked");

    private final String value;

    CredentialStatus(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }
}
