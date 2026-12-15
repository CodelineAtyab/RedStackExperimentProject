package com.example.ObjectChaining.dto;

public class CustomerResponse {
    //return 3
    private String id;
    private  String name;
    private String message;

    public CustomerResponse(String id, String name, String message) {
        this.id = id;
        this.name = name;
        this.message = message;
    }
    public String getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public String getMessage() {
        return message;
    }
   //Chaining setter
   public CustomerResponse setMessage(String message){
        this.message=message;
        return this;
   }
}
