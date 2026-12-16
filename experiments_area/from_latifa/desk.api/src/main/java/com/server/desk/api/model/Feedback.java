package com.server.desk.api.model;

public class Feedback {

    private Integer id;
    private String name;
    private String message;

    public Feedback() {
    }

    public Feedback(Integer id, String name, String message) {
        this.id = id;
        this.name = name;
        this.message = message;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}