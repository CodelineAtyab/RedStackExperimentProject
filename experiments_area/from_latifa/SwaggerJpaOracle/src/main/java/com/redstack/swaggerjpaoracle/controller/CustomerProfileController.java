package com.redstack.swaggerjpaoracle.controller;

import com.redstack.swaggerjpaoracle.dto.CustomerResponse;
import com.redstack.swaggerjpaoracle.model.Customer;
import com.redstack.swaggerjpaoracle.service.CustomerService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/customers/profile")
public class CustomerProfileController {

    @Autowired
    private CustomerService customerService;

    // Get the logged-in customer's profile
    @GetMapping
    public ResponseEntity<?> getProfile(Authentication authentication) {

        String username = authentication.getName();

        String customerId =
                customerService.getCustomerIdByUsername(username);

        if (customerId == null) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Customer ID not found for this user");
        }

        Customer customer =
                customerService.getSpecificCustomer(customerId);

        if (customer == null) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer not found");
        }

        CustomerResponse response = new CustomerResponse();

        response.setId(customer.getId());
        response.setName(customer.getName());

        return ResponseEntity.ok(response);
    }
}