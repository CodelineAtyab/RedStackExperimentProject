package com.SpringCustomer.feedback.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;


@Service
public class UserAccountService {
    private HashMap<String, String> userAccounts; //storing username indicates to which customer id

    String username;
    String id;

    // Constructor
    public UserAccountService() {
        userAccounts = new HashMap<>();
        setUser("customer1", "C001");
        setUser("customer2", "C002");
    }

    public void setUser(String username, String id){
        userAccounts.put(username, id);
    }

    public String getCustomerId(String username) {
        return userAccounts.get(username);
    }

}
