package com.mct.dms.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Roles {

    ADMIN, WRITE, READ, VIEW, FORBIDDEN;

     @JsonCreator
    public static Roles fromString(String value) {
        for (Roles role : Roles.values()) {
            if (role.name().equalsIgnoreCase(value)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Unknown role: " + value);
    }

    @JsonValue
    public String toValue() {
        return name();
    }

}
