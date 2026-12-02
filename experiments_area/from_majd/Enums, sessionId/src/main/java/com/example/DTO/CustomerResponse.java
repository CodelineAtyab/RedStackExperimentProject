package com.example.DTO;

public class CustomerResponse {

public String customerId, message, messageType;

public CustomerResponse(){


}


public CustomerResponse setCustomerId(String id){
    customerId=id;

    return this;
}

public CustomerResponse setCustomerMessage(String message){

    this.message=message;

    return this;
}





}
