package com.example.employee_api.dto;

import com.example.employee_api.enums.FeedbackType;

public class FeedbackUpdateRequest {
    public String message;
    public FeedbackType type;
    public String customerId;
}
