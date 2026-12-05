package com.redstack.employeeApi;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class CustomerUserStore {
    private final Map<String, String> users = new HashMap<>();
    public CustomerUserStore() {
        users.put("customer1", "1");
        users.put("customer2", "2");
    }

    public String getCustomerId(String username){
        return users.get(username);
    }

}
