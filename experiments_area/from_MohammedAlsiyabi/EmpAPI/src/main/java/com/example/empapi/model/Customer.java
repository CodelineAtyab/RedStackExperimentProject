package com.example.empapi.model;

public class Customer {
    private String id;
    private String name;
    private String internalNote; // internal only, never part of the API

    public Customer(String name) {
        this.name = name;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getInternalNote() { return internalNote; }
    public void setInternalNote(String internalNote) { this.internalNote = internalNote; }
}
