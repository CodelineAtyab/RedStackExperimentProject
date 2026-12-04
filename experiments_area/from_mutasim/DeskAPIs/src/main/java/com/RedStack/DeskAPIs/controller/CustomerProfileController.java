package com.RedStack.DeskAPIs.controller;

import com.RedStack.DeskAPIs.dto.CustomerResponse;
import com.RedStack.DeskAPIs.model.Customer;
import com.RedStack.DeskAPIs.security.ApiUserStore;
import com.RedStack.DeskAPIs.service.CustomerService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/customers/profile")
public class CustomerProfileController {

    private final CustomerService customerService;
    private final ApiUserStore apiUserStore;

    public CustomerProfileController(
            CustomerService customerService,
            ApiUserStore apiUserStore) {

        this.customerService = customerService;
        this.apiUserStore = apiUserStore;
    }

    @GetMapping
    public ResponseEntity<CustomerResponse> getProfile(
            Authentication authentication) {

        String username = authentication.getName();

        String customerId = apiUserStore.findCustomerId(username);

        if (customerId == null) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    new CustomerResponse(null, null)
                            .setMessage("No customer profile is linked to this account")
                            .setMessageType("Error"));
        }

        Customer customer =
                customerService.getSpecificCustomer(customerId);

        if (customer == null) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    new CustomerResponse(null, null)
                            .setMessage("Your customer profile was not found")
                            .setMessageType("Error"));
        }

        return ResponseEntity.status(HttpStatus.OK).body(
                new CustomerResponse(customer.id, customer.name)
                        .setMessage("Your customer profile")
                        .setMessageType("Success"));
    }
}