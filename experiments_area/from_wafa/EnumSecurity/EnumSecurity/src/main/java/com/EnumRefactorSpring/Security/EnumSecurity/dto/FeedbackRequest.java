package com.EnumRefactorSpring.Security.EnumSecurity.dto;

import com.EnumRefactorSpring.Security.EnumSecurity.enums.FeedbackType;

public class FeedbackRequest {

    public String message;
    public FeedbackType type;

    public FeedbackRequest() {
    }
}