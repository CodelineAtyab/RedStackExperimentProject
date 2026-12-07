package com.redstack.feedbackcrudcustomerlink.dto;

public class CustomerResponse {
    private String id;
    private String name;
    private String messageType;

    public CustomerResponse() {
    }

    public CustomerResponse(String id, String name, String messageType) {
        this.id = id;
        this.name = name;
        this.messageType = messageType;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMessageType() {
        return messageType;
    }

    public CustomerResponse setMessageType(String messageType) {
        this.messageType = messageType;
        return this;
    }
}
