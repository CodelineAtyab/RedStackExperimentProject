package com.redstack.employees.service;

import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class CustomerUserStore {

    private final Map<String, String> customerIds = Map.of(
            "customer1", "C001",
            "customer2", "C002"
    );

    public String getCustomerId(String username) {
        return customerIds.get(username);
    }
}