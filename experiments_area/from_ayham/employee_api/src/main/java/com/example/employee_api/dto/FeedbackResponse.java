package com.example.employee_api.dto;

import com.example.employee_api.enums.FeedbackType;

public class FeedbackResponse {
    public String id;
    public String comment;
    public FeedbackType type;
    public String belongsToId;

    public FeedbackResponse(String id, String comment, FeedbackType type, String belongsToId) {
        this.id = id;
        this.comment = comment;
        this.type = type;
        this.belongsToId = belongsToId;
    }
}
