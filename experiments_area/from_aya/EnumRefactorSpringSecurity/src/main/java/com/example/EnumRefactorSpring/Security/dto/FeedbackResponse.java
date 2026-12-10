package com.example.EnumRefactorSpring.Security.dto;
import com.example.EnumRefactorSpring.Security.enums.FeedbackType;

public class FeedbackResponse {

    private String id;
    private String message;
    private String customerId;
    private FeedbackType type;
    private String responseMessage;

    public FeedbackResponse(String id, String message, String customerId,
                            FeedbackType type, String responseMessage) {
        this.id = id;
        this.message = message;
        this.customerId = customerId;
        this.type = type;
        this.responseMessage = responseMessage;
    }

    public String getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public String getCustomerId() {
        return customerId;
    }

    public FeedbackType getType() {
        return type;
    }

    public String getResponseMessage() {
        return responseMessage;
    }

    public FeedbackResponse setResponseMessage(String responseMessage) {
        this.responseMessage = responseMessage;
        return this;
    }
}
