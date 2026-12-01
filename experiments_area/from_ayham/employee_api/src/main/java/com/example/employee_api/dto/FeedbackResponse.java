package com.example.employee_api.dto;

public class FeedbackResponse {
    public String comment;
    public String type;
    public String belongsToId;

    public FeedbackResponse(String comment, String type, String belongsToId) {
        this.comment = comment;
        this.type = type;
        this.belongsToId = belongsToId;
    }
}
