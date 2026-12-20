package com.redstack.EmployeesApi.controller;

import com.redstack.EmployeesApi.config.InMemoryAccountStore;
import com.redstack.EmployeesApi.model.Customer;
import com.redstack.EmployeesApi.service.CustomerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/customers")
public class CustomerProfileController {
    private final CustomerService customerService;
    private final InMemoryAccountStore accountStore;

    public CustomerProfileController(
            CustomerService customerService,
            InMemoryAccountStore accountStore) {
        this.customerService = customerService;
        this.accountStore = accountStore;
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getMyProfile(Authentication authentication) {
        String username = authentication.getName();
        String customerId = accountStore.findCustomerId(username);

        if (customerId == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "message",
                            "No customer profile is associated with this user"));
        }

        Optional<Customer> customer =
                customerService.getCustomerById(customerId);

        if (customer.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "message",
                            "Customer " + customerId + " was not found"));
        }

        return ResponseEntity.ok(customer.get());
    }
}