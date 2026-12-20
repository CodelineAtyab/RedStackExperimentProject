
package com.noor.employeesapi.controller;

import com.noor.employeesapi.dto.CustomerRequest;
import com.noor.employeesapi.dto.CustomerResponse;
import com.noor.employeesapi.model.Customer;
import com.noor.employeesapi.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private static final Logger log = LoggerFactory.getLogger(CustomerController.class);

    @Autowired
    private CustomerService customerService;

    private CustomerResponse toResponse(Customer customer) {
        CustomerResponse response = new CustomerResponse();
        response.setId(customer.getId());
        response.setName(customer.getName());
        response.setEmail(customer.getEmail());
        return response;
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(Authentication authentication) {

        Map<String, String> customerEmails = new HashMap<>();
        customerEmails.put("customer1", "customer1@example.com");
        customerEmails.put("customer2", "customer2@example.com");

        String username = authentication.getName();
        String email = customerEmails.get(username);

        if (email == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("No customer profile assigned");
        }

        Customer customer = customerService.getCustomerByEmail(email);

        if (customer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer not found");
        }

        return ResponseEntity.ok(toResponse(customer));
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        List<CustomerResponse> customers = new ArrayList<>();

        for (Customer customer : customerService.getAllCustomers()) {
            customers.add(toResponse(customer));
        }

        return ResponseEntity.ok(customers);
    }

    @GetMapping("/search")
    public ResponseEntity<List<CustomerResponse>> searchCustomers(
            @RequestParam String text) {

        List<CustomerResponse> customers = new ArrayList<>();

        for (Customer customer : customerService.searchCustomersByName(text)) {
            customers.add(toResponse(customer));
        }

        log.info("Found {} customers for search text {}", customers.size(), text);

        if (customers.isEmpty()) {
            log.warn("No customers found for search text {}", text);
        }

        return ResponseEntity.ok(customers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCustomerById(
            @PathVariable String id) {

        Customer customer = customerService.getCustomerById(id);

        if (customer == null) {
            log.warn("Customer with ID {} not found", id);

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer not found");
        }

        return ResponseEntity.ok(toResponse(customer));
    }

    @PostMapping
    public ResponseEntity<?> addCustomer(
            @RequestBody CustomerRequest request) {

        if (request.getName() == null || request.getName().isBlank()
                || request.getEmail() == null || request.getEmail().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Name and email are required");
        }

        Customer customer = new Customer(
                request.getName(),
                request.getEmail()
        );

        customerService.addCustomer(customer);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(customer));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCustomer(
            @PathVariable String id,
            @RequestBody CustomerRequest request) {

        if (request.getName() == null || request.getName().isBlank()
                || request.getEmail() == null || request.getEmail().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Name and email are required");
        }

        Customer updatedCustomer = new Customer(
                request.getName(),
                request.getEmail()
        );

        Customer customer = customerService.updateCustomer(
                id, updatedCustomer
        );

        if (customer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer not found");
        }

        return ResponseEntity.ok(toResponse(customer));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCustomer(@PathVariable String id) {

        if (customerService.deleteCustomer(id)) {
            return ResponseEntity.accepted()
                    .body("Customer deleted successfully");
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Customer not found");
    }
}
