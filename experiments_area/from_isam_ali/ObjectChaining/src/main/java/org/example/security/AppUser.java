package org.example.security;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

// A logged-in user: username, password and role (from Spring's User class)
// plus the id of the customer this user is (null for admin and maintainer).
public class AppUser extends User {

    private final String customerId;

    public AppUser(String username, String encodedPassword, String role, String customerId) {
        super(username, encodedPassword, List.of(new SimpleGrantedAuthority("ROLE_" + role)));
        this.customerId = customerId;
    }

    public String getCustomerId() {
        return customerId;
    }
}