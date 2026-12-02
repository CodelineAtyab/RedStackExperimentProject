package com.reddesk.desk_api.model;

public class AppUser {

    private final String username;
    private final String encodedPassword;
    private final String role;
    private final String customerId;

    public AppUser(String username, String encodedPassword, String role, String customerId) {
        this.username = username;
        this.encodedPassword = encodedPassword;
        this.role = role;
        this.customerId = customerId;
    }

    public String getUsername() {
        return username;
    }

    public String getEncodedPassword() {
        return encodedPassword;
    }

    public String getRole() {
        return role;
    }

    public String getCustomerId() {
        return customerId;
    }
}
