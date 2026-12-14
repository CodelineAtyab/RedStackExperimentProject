package Header.CustomerIdHeader.model;

import Header.CustomerIdHeader.enums.FeedbackType;

public class Feedback {

    private String id;
    private String comment;
    private String belongsToId;
    private FeedbackType type;

    public Feedback() {
    }

    public Feedback(String id, String comment, String belongsToId, FeedbackType type) {
        this.id = id;
        this.comment = comment;
        this.belongsToId = belongsToId;
        this.type = type;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getBelongsToId() {
        return belongsToId;
    }

    public void setBelongsToId(String belongsToId) {
        this.belongsToId = belongsToId;
    }

    public FeedbackType getType() {
        return type;
    }

    public void setType(FeedbackType type) {
        this.type = type;
    }
}
