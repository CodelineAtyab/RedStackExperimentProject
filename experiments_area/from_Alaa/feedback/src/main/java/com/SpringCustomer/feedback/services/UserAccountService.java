package com.SpringCustomer.feedback.services;

import org.springframework.stereotype.Service;

import java.util.HashMap;

@Service
public class UserAccountService {

    private final HashMap<String, String> userAccounts;

    // Constructor
    public UserAccountService() {
        userAccounts = new HashMap<>();
    }

    // Link username to customer ID
    public void setUser(String username, String id) {
        userAccounts.put(username, id);
    }

    // Get the customer ID using the username
    public String getCustomerId(String username) {
        return userAccounts.get(username);
    }
}