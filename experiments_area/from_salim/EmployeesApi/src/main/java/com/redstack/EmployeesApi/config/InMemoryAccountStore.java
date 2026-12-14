package com.redstack.EmployeesApi.config;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class InMemoryAccountStore {
    private final Map<String, UserDetails> users;
    private final Map<String, String> customerIds;

    public InMemoryAccountStore(PasswordEncoder passwordEncoder) {
        this.users = Map.of(
                "admin", createUser("admin", "admin123", "ADMIN", passwordEncoder),
                "maintainer", createUser("maintainer", "maintainer123", "MAINTAINER", passwordEncoder),
                "customer1", createUser("customer1", "customer123", "CUSTOMER", passwordEncoder),
                "customer2", createUser("customer2", "customer456", "CUSTOMER", passwordEncoder)
        );

        this.customerIds = Map.of("customer1", "C001", "customer2", "C002");
    }

    private UserDetails createUser(
            String username,
            String rawPassword,
            String role,
            PasswordEncoder passwordEncoder) {
        return User.withUsername(username).password(passwordEncoder.encode(rawPassword)).roles(role).build();
    }

    public Map<String, UserDetails> getUsers() {
        return users;
    }

    public String findCustomerId(String username) {
        return customerIds.get(username);
    }
}