package com.redstack.EmployeesApi.dto;

import com.redstack.EmployeesApi.enums.FeedbackType;

public class FeedbackUpdateRequest {
    public String message;
    public String customerId;
    public FeedbackType type;
}
