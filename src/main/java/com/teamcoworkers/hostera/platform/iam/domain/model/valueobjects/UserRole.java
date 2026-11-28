package com.teamcoworkers.hostera.platform.iam.domain.model.valueobjects;

/**
 * Role that describes what a user does in the organization. It is shown in the account menu and
 * grants no permissions yet: every user reaches all the properties of the organization.
 */
public enum UserRole {
    OPERATIONS_MANAGER("OperationsManager"),
    OPERATOR("Operator");

    private final String value;

    UserRole(String value) {
        this.value = value;
    }

    /** @return the name of the role exchanged with the clients, such as {@code OperationsManager} */
    public String value() {
        return value;
    }

    public static UserRole fromValue(String value) {
        if (value != null)
            for (var candidate : values())
                if (candidate.value.equalsIgnoreCase(value.trim()) || candidate.name().equalsIgnoreCase(value.trim()))
                    return candidate;
        throw new IllegalArgumentException("Role must be OperationsManager or Operator");
    }
}
