package com.redstack.feedbackcrudcustomerlink.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CustomerProfileController {

    private static final Map<String, String> CUSTOMER_IDS_BY_USERNAME = Map.of(
            "customer1", "C001",
            "customer2", "C002");

    public record CustomerProfile(String username, String customerId) {
    }

    @GetMapping("/customers/profile")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> getProfile(Authentication authentication) {
        String username = authentication.getName();
        String customerId = CUSTOMER_IDS_BY_USERNAME.get(username);
        if (customerId == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("No customer ID is linked to this user");
        }
        return ResponseEntity.ok(new CustomerProfile(username, customerId));
    }
}
