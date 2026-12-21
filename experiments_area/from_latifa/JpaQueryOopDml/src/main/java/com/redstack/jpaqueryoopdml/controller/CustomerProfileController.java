package com.redstack.jpaqueryoopdml.controller;

import com.redstack.jpaqueryoopdml.dto.CustomerResponse;
import com.redstack.jpaqueryoopdml.model.Customer;
import com.redstack.jpaqueryoopdml.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/customers/profile")
public class CustomerProfileController {

    private static final Logger log =
            LoggerFactory.getLogger(CustomerProfileController.class);

    @Autowired
    private CustomerService customerService;

    // Get the logged-in customer's profile
    @GetMapping
    public ResponseEntity<?> getProfile(Authentication authentication) {

        String username = authentication.getName();

        String customerId =
                customerService.getCustomerIdByUsername(username);

        if (customerId == null) {
            log.warn("Customer ID not found for authenticated user");

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Customer ID not found for this user");
        }

        Customer customer =
                customerService.getSpecificCustomer(customerId);

        if (customer == null) {
            log.warn("Customer not found for profile request");

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer not found");
        }

        CustomerResponse response = new CustomerResponse();
        response.setId(customer.getId());
        response.setName(customer.getName());

        log.info("Customer profile retrieved successfully");

        return ResponseEntity.ok(response);
    }
}