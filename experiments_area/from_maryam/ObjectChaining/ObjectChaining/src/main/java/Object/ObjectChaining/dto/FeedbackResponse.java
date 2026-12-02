package Object.ObjectChaining.dto;

public class FeedbackResponse {

    private String feedbackId;
    private String message;
    private String customerId;

    public FeedbackResponse(String feedbackId,String message, String customerId){

        this.feedbackId = feedbackId;
        this.message = message;
        this.customerId = customerId;
    }

    public FeedbackResponse setFeedbackId(String feedbackId) {
        this.feedbackId = feedbackId;
        return this;
    }

    public String getFeedbackId() {
        return feedbackId;
    }

    public String getMessage() {
        return message;
    }

    public String getCustomerId() {
        return customerId;
    }
}
