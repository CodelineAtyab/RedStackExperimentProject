package com.redstack.feedbackcrudcustomerlink.model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum FeedbackType {
    PRAISE,
    COMPLAIN,
    SUGGESTION;

    /**
     * Accepts only the exact enum names. Without this, Jackson also accepts
     * numbers as enum ordinals (for example 1 becomes COMPLAIN).
     */
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static FeedbackType fromJson(String value) {
        for (FeedbackType type : values()) {
            if (type.name().equals(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException(
                "Invalid feedback type: " + value + ". Allowed: PRAISE, COMPLAIN, SUGGESTION");
    }
}
