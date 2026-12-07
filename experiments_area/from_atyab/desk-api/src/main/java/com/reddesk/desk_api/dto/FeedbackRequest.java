package com.reddesk.desk_api.dto;

import com.reddesk.desk_api.enums.FeedbackType;

public class FeedbackRequest {
    public String comment;
    public FeedbackType type;
    public String belongsToId;

    public FeedbackRequest(String comment, FeedbackType type, String belongsToId) {
        this.comment = comment;
        this.type = type;
        this.belongsToId = belongsToId;
    }
}
