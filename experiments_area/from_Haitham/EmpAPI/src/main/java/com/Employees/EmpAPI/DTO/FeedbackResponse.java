package com.Employees.EmpAPI.DTO;

import com.Employees.EmpAPI.enums.FeedbackType;

public record FeedbackResponse(
        String id,
        String customerId,
        String message,
        FeedbackType type
) {
}
