package com.reddesk.desk_api.dto;

public class CustomerResponse {

    public String customerId;
    public String name;
    public String message;
    public String messageType;

    public CustomerResponse(String name, String message, String messageType) {
        this.name = name;
        this.message = message;
        this.messageType = messageType;
    }

    public CustomerResponse setCustomerId(String customerId) {
        this.customerId = customerId;
        return this;
    }
}