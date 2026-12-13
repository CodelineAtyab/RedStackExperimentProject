package com.example.ObjectChaining.dto;

public class CustomerRequest {
    private String name;//

    public CustomerRequest(){//allow java to create customerReq without provide value

    }
    public CustomerRequest(String name){
        this.name = name;

    }
    //getter
    public String getName(){
        return name;
    }
    // setter

    public void setName(String name) {
        this.name = name;
    }
}
