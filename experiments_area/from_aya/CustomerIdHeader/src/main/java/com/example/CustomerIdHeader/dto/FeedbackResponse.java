package com.example.CustomerIdHeader.dto;

import com.example.CustomerIdHeader.enums.FeedbackType;
import com.fasterxml.jackson.annotation.JsonProperty;

public class FeedbackResponse {

    private String id;

    @JsonProperty("comment")
    private String message;

    @JsonProperty("belongsToId")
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