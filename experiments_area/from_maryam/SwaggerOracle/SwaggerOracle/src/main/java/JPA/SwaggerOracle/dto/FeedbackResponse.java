package JPA.SwaggerOracle.dto;

import JPA.SwaggerOracle.enums.FeedbackType;

public class FeedbackResponse {

    private String feedbackId;
    private String comment;
    private String belongsToId;
    private FeedbackType type;

    public FeedbackResponse(String feedbackId, String comment, String belongsToId, FeedbackType type) {
        this.feedbackId = feedbackId;
        this.comment = comment;
        this.belongsToId = belongsToId;
        this.type = type;
    }

    public String getFeedbackId() {

        return feedbackId;
    }

    public String getComment() {
        return comment;
    }

    public String getBelongsToId() {
        return belongsToId;
    }

    public FeedbackType getType() {
        return type;
    }
}
