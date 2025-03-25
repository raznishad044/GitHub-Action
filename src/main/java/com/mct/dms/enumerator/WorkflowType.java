package com.mct.dms.enumerator;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum WorkflowType {

    ACKNOWLEDGER,
    REVIEWER,
    APPROVAL;


     @JsonCreator
    public static WorkflowType fromString(String value) {
        if (value == null) return null;
        try {
            return WorkflowType.valueOf(value.toUpperCase()); // Ensures case insensitivity
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid workflow type: " + value);
        }
    }

    @JsonValue
    public String toJson() {
        return this.name();
    }


}

