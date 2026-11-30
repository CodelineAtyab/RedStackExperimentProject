package com.abdullah.employees;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum FeedbackType {
    PRAISE,
    COMPLAIN,
    SUGGESTION;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static FeedbackType fromJson(String value) {
        return FeedbackType.valueOf(value);
    }
}
