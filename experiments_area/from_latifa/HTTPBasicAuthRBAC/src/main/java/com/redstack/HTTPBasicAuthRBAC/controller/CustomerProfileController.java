package com.redstack.httpbasicauthrbac.controller;

import com.redstack.httpbasicauthrbac.dto.CustomerResponse;
import com.redstack.httpbasicauthrbac.model.Customer;
import org.springframework.security.core.Authentication;
import com.redstack.httpbasicauthrbac.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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