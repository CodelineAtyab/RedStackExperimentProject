package com.Employees.EmpAPI.DTO;

import com.Employees.EmpAPI.enums.FeedbackType;

public class FeedbackRequest {
    public String id;
    public String message;
    public FeedbackType type;

    public FeedbackRequest() {
    }
}
