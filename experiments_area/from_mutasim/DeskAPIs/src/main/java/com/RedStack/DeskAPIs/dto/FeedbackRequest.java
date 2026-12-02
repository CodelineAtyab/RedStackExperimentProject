package com.RedStack.DeskAPIs.dto;

public class FeedbackRequest {
    public String customerId;
    public String comment;

    public FeedbackRequest(){}

    public FeedbackRequest(String customerId, String comment) {
        this.customerId = customerId;
        this.comment = comment;
    }
}

/*
-- Client Sends:
{
    "customerId": "c1",
    "comment": "Excellent service"
}
*/