package com.example.empapi.service;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class UserAccountService {
    private final Map<String, String> customerIdsByUsername = Map.of(
            "customer1", "C001",
            "customer2", "C002");

    public String getCustomerId(String username) {
        return customerIdsByUsername.get(username);
    }
}