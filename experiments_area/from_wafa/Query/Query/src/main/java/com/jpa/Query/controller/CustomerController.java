package com.jpa.Query.controller;

import com.jpa.Query.dto.CustomerRequest;
import com.jpa.Query.dto.CustomerResponse;
import com.jpa.Query.service.CustomerService;
import com.jpa.Query.service.FeedbackService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/customers")
@PreAuthorize("hasRole('ADMIN')")
public class CustomerController {

    private static final Logger log = LoggerFactory.getLogger(CustomerController.class);

    @Autowired
    private CustomerService customerService;

    @Autowired
    private FeedbackService feedbackService;

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {

        return ResponseEntity.status(HttpStatus.OK)
                .body(customerService.getAllCustomers());
    }

    @GetMapping("/search")
    public ResponseEntity<List<CustomerResponse>> searchCustomers(@RequestParam String text) {

        List<CustomerResponse> customers = customerService.searchCustomers(text);

        if (customers.isEmpty()) {

            log.warn("GET /customers/search - no customers found for {}", text);

        } else {

            log.info("GET /customers/search - returned {} customers", customers.size());
        }

        return ResponseEntity.status(HttpStatus.OK).body(customers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomer(@PathVariable String id) {

        CustomerResponse response = customerService.getCustomer(id);

        if (response == null) {

            CustomerResponse error = new CustomerResponse(null)
                    .setCustomerId(id)
                    .setMessage("Customer " + id + " not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> addCustomer(
            @RequestBody(required = false) CustomerRequest request) {

        if (request == null || request.name == null || request.name.isBlank()) {

            CustomerResponse response = new CustomerResponse(null)
                    .setMessage("Name is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(customerService.addCustomer(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable String id,
            @RequestBody(required = false) CustomerRequest request) {

        if (request == null || request.name == null || request.name.isBlank()) {

            CustomerResponse response = new CustomerResponse(null)
                    .setCustomerId(id)
                    .setMessage("Name is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        if (!customerService.customerExists(id)) {

            CustomerResponse response = new CustomerResponse(null)
                    .setCustomerId(id)
                    .setMessage("Customer " + id + " not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        return ResponseEntity.status(HttpStatus.OK)
                .body(customerService.updateCustomer(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<CustomerResponse> deleteCustomer(@PathVariable String id) {

        if (!customerService.customerExists(id)) {

            CustomerResponse response = new CustomerResponse(null)
                    .setCustomerId(id)
                    .setMessage("Customer " + id + " not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        feedbackService.deleteFeedbackForCustomer(id);

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(customerService.deleteCustomer(id));
    }

    @DeleteMapping
    public ResponseEntity<CustomerResponse> deleteAllCustomers() {

        feedbackService.deleteAllFeedback();

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(customerService.deleteAllCustomers());
    }

    @GetMapping("/profile")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<CustomerResponse> getProfile(Authentication authentication) {

        String username = authentication.getName();

        String customerId = customerService.getCustomerId(username);

        if (customerId == null) {

            CustomerResponse response = new CustomerResponse(null)
                    .setMessage("No customer profile assigned");

            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        CustomerResponse response = customerService.getCustomer(customerId);

        if (response == null) {

            CustomerResponse error = new CustomerResponse(null)
                    .setMessage("Customer profile not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}