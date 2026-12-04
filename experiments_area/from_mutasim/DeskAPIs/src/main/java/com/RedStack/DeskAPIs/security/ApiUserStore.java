package com.RedStack.DeskAPIs.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

import java.util.HashMap;
import java.util.Map;

public class ApiUserStore extends InMemoryUserDetailsManager {

    private final Map<String, String> customerLinks = new HashMap<>();

    public ApiUserStore(PasswordEncoder encoder) {

        addAccount("admin", "admin123",
                "ADMIN", null, encoder);

        addAccount("maintainer", "maintainer123",
                "MAINTAINER", null, encoder);

        addAccount("customer1", "customer123",
                "CUSTOMER", "C001", encoder);

        addAccount("customer2", "customer456",
                "CUSTOMER", "C002", encoder);
    }

    private void addAccount(
            String username,
            String password,
            String role,
            String customerId,
            PasswordEncoder encoder) {

        createUser(User.withUsername(username)
                .password(encoder.encode(password))
                .roles(role)
                .build());

        // Only customer accounts have a customer ID.
        if (customerId != null) {
            customerLinks.put(username, customerId);
        }
    }

    public String findCustomerId(String username) {
        return customerLinks.get(username);
    }
}