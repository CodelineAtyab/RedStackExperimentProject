package com.example.PractisingReadingRequest.controller;

import com.example.PractisingReadingRequest.dto.CustomerResponse;
import com.example.PractisingReadingRequest.model.Customer;
import com.example.PractisingReadingRequest.service.CustomerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ProfileController {

    private static final Map<String, String> CUSTOMER_IDS = Map.of(
            "customer1", "C001",
            "customer2", "C002"
    );

    private final CustomerService customerService;

    public ProfileController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/customers/profile")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<CustomerResponse> getProfile(Authentication authentication) {
        String customerId = CUSTOMER_IDS.get(authentication.getName());

        if (customerId == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new CustomerResponse(null, null).setMessage("this user has no customer profile"));
        }

        Customer customer = customerService.findById(customerId);
        if (customer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new CustomerResponse(customerId, null).setMessage("customer not found"));
        }

        return ResponseEntity.ok(
                new CustomerResponse(customer.getId(), customer.getName()).setMessage("Your profile"));
    }
}