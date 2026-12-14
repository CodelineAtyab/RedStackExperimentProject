package com.redstack.team_server;

public class Feedback {

    private Integer id;
    private String name;
    private String message;

    // Empty constructor
    public Feedback() {
    }

    // Constructor with values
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

    public void setId(Integer id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}