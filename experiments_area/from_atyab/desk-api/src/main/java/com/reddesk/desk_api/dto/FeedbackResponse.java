package com.reddesk.desk_api.dto;

import com.reddesk.desk_api.enums.FeedbackType;

public class FeedbackResponse {
    public String comment;
    public FeedbackType type;
    public String belongsToId;

    public FeedbackResponse(String comment, FeedbackType type, String belongsToId) {
        this.comment = comment;
        this.type = type;
        this.belongsToId = belongsToId;
    }
}
